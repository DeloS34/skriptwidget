# QuickJS uses JNI and Java interface proxies. Keep bridge method names stable.
-keep class app.scriptly.engine.** { *; }
-keep class app.cash.quickjs.** { *; }
