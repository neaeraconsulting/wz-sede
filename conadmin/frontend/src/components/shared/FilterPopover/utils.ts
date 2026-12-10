import type {
  FilterSectionConfig,
  FilterValues,
  FilterValuesArray,
} from "./types"

export const toArrayRecord = (values: FilterValues): FilterValuesArray => {
  const out: FilterValuesArray = {}
  for (const [key, set] of Object.entries(values)) {
    out[key] = Array.from(set)
  }
  return out
}

export const buildInitialValues = (
  sections: FilterSectionConfig[],
  initialValues: Record<string, string[]>
): FilterValues => {
  const result: FilterValues = {}
  for (const section of sections) {
    const allowed = new Set(section.options.map((o) => o.value))
    const incoming = initialValues[section.key] ?? []
    result[section.key] = new Set(incoming.filter((v) => allowed.has(v)))
  }
  return result
}
