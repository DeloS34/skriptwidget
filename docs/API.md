# Scriptly JavaScript API (current scaffold)

This document describes APIs implemented in the current project. It is not a claim of full Scriptable compatibility.

## Script lifecycle

- `config.runsInWidget`: true when executed for a home-screen widget.
- `config.scriptName`: current script name.
- `Script.setWidget(widget)`: serializes a `ListWidget` for Glance rendering.
- `Script.complete()`: reserved compatibility method; currently a no-op.

## Widgets

- `new ListWidget()`
- `widget.backgroundColor = new Color('#1C1C1E')`
- `widget.addText(text)` returns a text element with `text`, `textColor`, and `font`.
- `widget.addSpacer(length)`
- `widget.addStack()` returns a stack supporting `layoutHorizontally()` and `layoutVertically()`.
- `presentSmall()`, `presentMedium()`, `presentLarge()` all submit the same model; host sizing/layout adaptation is still pending.

## Styling

- `Color(hex)`, plus `white()`, `black()`, `gray()`, `red()`, `green()`, `blue()`, `orange()`, `clear()`.
- `Font.systemFont(size)`, `boldSystemFont(size)`, `title1()`, `headline()`, `body()`, `caption1()`.
- `DateFormatter().string(date)` supports `yyyy`, `MM`, `dd`, `HH`, `mm`, `ss`, `M`, `d`, `H`, and `m`.

## Android APIs

- `Device.model()`, `systemVersion()`, `batteryLevel()`, `isCharging()`, `isUsingDarkAppearance()`, `locale()`.
- `Request(url)` with `method`, `headers`, `body`, `loadString()`, and `loadJSON()`.
- `Pasteboard.paste()` and `Pasteboard.copy(text)`.
- `new Notification()` with `title`, `body`, and `schedule()`.
- `Location.current()` requires Android location permission.
- `CalendarEvent.today()` and `CalendarEvent.between(from, to)` require calendar read permission.
- `FileManager.local().readString(name)` / `writeString(name, content)` use the app-private sandbox.
- `Safari.open(url)` opens an external Android handler.
- `importModule(name)` loads `<name>.js` from the script repository using `module.exports`.

## Known limitations

Contacts, photo library, reminders, in-app WebView, interactive widget controls, image rendering, native alerts/tables, background refresh guarantees, and complete permission-request UX are not implemented yet. Android launcher refresh behavior is controlled by the system. Never put secrets in scripts or logs.
