import Color from "@arcgis/core/Color.js"
import { FieldDeviceDtoStatusEnum as FieldDeviceStatus } from "@client-api"

// A list of the colors used for different types of features in the mapping application.
export const Colors = {
  green: new Color("#baf9d0"),
  salmon: new Color("#fabb7c"),
  red: new Color("#fecaca"),
  blue: new Color("#0D98BA"),
  yellow: new Color("#fef08a"),
  white: new Color("#ffffff"),
  black: new Color("#000000"),
  gray: new Color("#9ca3af"),
  orange: new Color("#f97316"),
}

// Function that returns a lighter background version of a given color.
export function getBackgroundColor(color: Color): Color {
  return new Color({
    r: Math.min(color.r + 100, 255),
    g: Math.min(color.g + 100, 255),
    b: Math.min(color.b + 100, 255),
    a: color.a,
  })
}

// Function that returns a % shade of a given color
export function getColorShade(color: Color, percent: number): Color {
  const r = Math.round(color.r * (percent / 100))
  const g = Math.round(color.g * (percent / 100))
  const b = Math.round(color.b * (percent / 100))
  return new Color({ r, g, b, a: color.a })
}

// Function that returns a lower opacity version of a given color.
export function adjustAlpha(color: Color, alpha: number): Color {
  const clone = color.clone()
  clone.a = alpha
  return clone
}

export function colorToRgbaCssString(color: Color): string {
  const [r, g, b, a] = color.toRgba()
  return `rgba(${r}, ${g}, ${b}, ${a})`
}

export function getDeviceStatusColor(status: FieldDeviceStatus): Color {
  switch (status) {
    case FieldDeviceStatus.Ok:
      return Colors.green
    case FieldDeviceStatus.Warning:
      return Colors.yellow
    case FieldDeviceStatus.Error:
      return Colors.red
    default:
      return Colors.white
  }
}
