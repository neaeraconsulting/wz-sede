export const EMAIL_RE = /[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}/i
export const PHONE_RE = /\+?\d[\d\s().-]{6,}\d/

export type ParsedContactBits = {
  firstName: string
  lastName: string
  email: string
  phone: string
}

// Parses a freeform contact input string into its components.
// Should be extended in the future for more user specific parsing rules.
// Ie. being able to copy contacts from the IPD project table, directly into
// a contact form field
export function parseFreeformContact(input: string): ParsedContactBits {
  const raw = input.trim()

  const email = (raw.match(EMAIL_RE)?.[0] ?? "").trim()
  const phone = (raw.match(PHONE_RE)?.[0] ?? "").trim()

  const cleaned = raw
    .replace(email, " ")
    .replace(phone, " ")
    .replace(/[<>()[\];]/g, " ")
    .replace(/\s+/g, " ")
    .trim()

  let firstName = ""
  let lastName = ""

  if (cleaned) {
    if (cleaned.includes(",")) {
      const [lastPart, afterComma] = cleaned.split(",", 2)
      lastName = lastPart.trim()
      firstName = (afterComma ?? "").trim().split(/\s+/)[0] ?? ""
    } else {
      const parts = cleaned.split(/\s+/).filter(Boolean)
      if (parts.length === 1) {
        firstName = parts[0]
      } else if (parts.length > 1) {
        firstName = parts[0]
        lastName = parts[parts.length - 1]
      }
    }
  }

  return { firstName, lastName, email, phone }
}
