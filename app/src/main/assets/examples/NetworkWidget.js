// Simple network-powered widget. Replace the URL with a public JSON endpoint.
const widget = new ListWidget();
widget.backgroundColor = new Color('#202124');
const title = widget.addText('NETWORK DATA');
title.font = Font.boldSystemFont(12);
title.textColor = new Color('#8AB4F8');
widget.addSpacer(8);
try {
  const request = new Request('https://api.github.com/zen');
  const result = await request.loadString();
  const line = widget.addText(result.trim());
  line.font = Font.systemFont(14);
} catch (error) {
  const line = widget.addText('Request failed: ' + error.message);
  line.textColor = Color.red();
}
Script.setWidget(widget);
