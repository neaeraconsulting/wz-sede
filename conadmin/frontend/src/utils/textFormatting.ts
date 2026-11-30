export function enumToTitleCase(enumString: string | null): string {
  if (enumString === null) return ""

  return enumString
    .toLowerCase()
    .split("_")
    .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
    .join(" ")
}

/**
 * Converts a TypeScript enum to an array of options for use in form components.
 *
 * @param enumObj - The enum object to convert
 * @param labelOverrides - Optional map of enum values to custom labels
 * @param postLabelTransform - Optional function to further transform labels after initial conversion
 * @returns An array of options with value and label properties
 *
 * @example
 * enum Status {
 *   Active = "ACTIVE",
 *   Inactive = "INACTIVE",
 *   Unknown = "UNKNOWN"
 * }
 *
 * const options = enumToOptions(Status)
 * // Returns: [
 * //   { value: "ACTIVE", label: "Active" },
 * //   { value: "INACTIVE", label: "Inactive" },
 * //   { value: "UNKNOWN", label: "Unknown" }
 * // ]
 *
 * @example
 * enum LayerType {
 *   Base = "BASE",
 *   SpeedReduction = "SPEED_REDUCTION"
 * }
 *
 * const options = enumToOptions(LayerType, { BASE: "Vehicle Impact" })
 * // Returns: [
 * //   { value: "BASE", label: "Vehicle Impact" },
 * //   { value: "SPEED_REDUCTION", label: "Speed Reduction" }
 * // ]
 */
export function enumToOptions<T extends Record<string, string>>(
  enumObj: T,
  labelOverrides?: Partial<Record<T[keyof T], string>>,
  postLabelTransform?: (label: string) => string
): Array<{ value: T[keyof T]; label: string }> {
  return Object.values(enumObj).map((value) => {
    const enumValue = value as T[keyof T]
    let label = labelOverrides?.[enumValue] ?? enumToTitleCase(value)
    if (postLabelTransform) {
      label = postLabelTransform(label)
    }
    return {
      value: enumValue,
      label: label,
    }
  })
}

/**
 * Coverts a string to Sentence case.
 * E.g. "HELLO_WORLD" -> "Hello world"
 *
 * @param str - The string to convert
 * @returns The converted string in Sentence case
 */
import { RoadSubEventGetDto, TownGetDto } from "@client-api"

export function toSentenceCase(str: string): string {
  if (!str) return ""

  const lowerCased = str.toLowerCase().replace(/_/g, " ")
  return lowerCased.charAt(0).toUpperCase() + lowerCased.slice(1)
}

/**
 * Formats an array of towns into a display string.
 * Shows up to 2 town names, with "+ N more" for additional towns.
 *
 * @param towns - Array of TownGetDto objects
 * @returns Formatted string or null if no valid towns
 */
export function formatTownsText(towns: TownGetDto[]): string | null {
  if (towns.length === 0) return null

  const names = towns
    .map((t) => t.name)
    .filter(Boolean)
    .sort((a, b) => a!.localeCompare(b!))

  if (names.length === 0) return null
  if (names.length > 2)
    return `${names.slice(0, 2).join(", ")} + ${names.length - 2} more`

  return names.join(", ")
}

/**
 * Formats road sub-events into a location display string.
 * For a single section: "RT-1 0.5 to 1.2 (N)"
 * For multiple sections: "RT-1 + 2 sections"
 *
 * @param roadSubEvents - Array of RoadSubEventGetDto objects
 * @returns Formatted location string or empty string if no events
 */
export function formatLocationText(
  roadSubEvents?: RoadSubEventGetDto[]
): string {
  if (!roadSubEvents?.length) return ""

  const { route, milePostStart, milePostEnd, cardinalDirection } =
    roadSubEvents[0]

  if (roadSubEvents.length > 1)
    return `${route} + ${roadSubEvents.length - 1} sections`

  return `${route} ${milePostStart} to ${milePostEnd} (${cardinalDirection})`
}
