// A small offline-first widget. No API key or network connection is required.
const widget = new ListWidget();
widget.backgroundColor = new Color("#1C1C1E");

const title = widget.addText("SCRIPTLY");
title.textColor = Color.gray();
title.font = Font.boldSystemFont(11);

widget.addSpacer(8);
const now = new Date();
const time = widget.addText(now.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" }));
time.font = Font.boldSystemFont(30);
time.textColor = Color.white();

widget.addSpacer(4);
const date = widget.addText(now.toLocaleDateString([], { weekday: "long", day: "numeric", month: "long" }));
date.textColor = Color.gray();
date.font = Font.caption1();

widget.addSpacer();
const battery = widget.addText("Battery " + Math.round(Device.batteryLevel() * 100) + "%");
battery.textColor = Color.blue();

Script.setWidget(widget);
console.log("Clock widget rendered");
