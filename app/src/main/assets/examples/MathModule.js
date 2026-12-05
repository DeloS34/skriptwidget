// Example module. Import from another script with importModule("MathModule").
module.exports = {
  clamp(value, min, max) { return Math.min(max, Math.max(min, value)); },
  percent(value, total) { return total === 0 ? 0 : Math.round((value / total) * 100); }
};
