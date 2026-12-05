// Calendar preview for Scriptly. Requires calendar read permission to be granted.
const widget = new ListWidget();
widget.backgroundColor = new Color('#172033');
const heading = widget.addText('UPCOMING');
heading.font = Font.boldSystemFont(12);
heading.textColor = new Color('#8FB7FF');
widget.addSpacer(8);
const events = await CalendarEvent.today();
if (events.length === 0) {
  const empty = widget.addText('No events today');
  empty.font = Font.systemFont(16);
} else {
  for (const event of events.slice(0, 4)) {
    const row = widget.addStack();
    row.addText(new DateFormatter().string(event.startDate));
    row.addSpacer(8);
    const title = row.addText(event.title);
    title.font = Font.boldSystemFont(13);
    widget.addSpacer(6);
  }
}
Script.setWidget(widget);
