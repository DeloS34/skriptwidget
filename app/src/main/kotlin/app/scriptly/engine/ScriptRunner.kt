package app.scriptly.engine

import android.content.Context
import app.cash.quickjs.QuickJs
import app.scriptly.domain.Script
import app.scriptly.domain.ScriptRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Executes one script in a fresh QuickJS context. Native bridge calls are synchronous;
 * the small QuickJS job pump below drains Promise/async continuations before closing it. */
class ScriptRunner(private val ctx: Context, private val repo: ScriptRepository) {
    data class Result(val output: String, val widgetJson: String?, val error: String?)

    private val prelude by lazy {
        ctx.assets.open("runtime/scriptable.js").bufferedReader().use { it.readText() }
    }

    suspend fun run(script: Script, inWidget: Boolean = false): Result = withContext(Dispatchers.IO) {
        val logs = StringBuilder()
        var widget: String? = null
        var finished = false
        var scriptError: String? = null
        val bridge = AndroidBridge(
            ctx = ctx,
            repo = repo,
            onLog = { logs.appendLine(it) },
            onWidget = { widget = it },
            onFinished = { finished = true },
            onError = { message -> scriptError = message; finished = true },
        )
        val js = QuickJs.create()
        try {
            js.set("__native", NativeBridge::class.java, bridge)
            js.evaluate(
                "globalThis.config = { runsInWidget: $inWidget, " +
                    "scriptName: ${org.json.JSONObject.quote(script.name)} };"
            )
            js.evaluate(prelude, "scriptable.js")
            val wrapped = """
                (async function() {
                    try {
                        ${script.source}
                    } catch (e) {
                        __native.fail(e && e.stack ? String(e.stack) : String(e));
                    } finally {
                        __native.finish();
                    }
                })();
            """.trimIndent()
            js.evaluate(wrapped, "${script.name}.js")

            // quickjs-java exposes executePendingJobs in supported versions. Reflection keeps
            // this scaffold source-compatible if that method changes between library builds.
            val pump = js.javaClass.methods.firstOrNull { it.name == "executePendingJobs" }
            if (pump != null) {
                var turns = 0
                while (!finished && turns++ < 10_000) {
                    when (pump.parameterCount) {
                        0 -> pump.invoke(js)
                        1 -> pump.invoke(js, 1_000)
                        else -> break
                    }
                }
            }
            if (!finished && scriptError == null) {
                scriptError = "Script did not finish. Async timers and long-running event loops are not supported yet."
            }
            Result(logs.toString().trim(), widget, scriptError)
        } catch (e: Exception) {
            Result(logs.toString().trim(), widget, e.cause?.message ?: e.message)
        } finally {
            js.close()
        }
    }
}
