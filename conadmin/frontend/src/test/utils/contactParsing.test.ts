import { describe, it, expect } from "vitest"
import { parseFreeformContact } from "../../utils/contactParsing"

describe("parseFreeformContact", () => {
  it("parses basic contact info", () => {
    const result = parseFreeformContact("John Doe john@example.com 555-1234")

    expect(result.firstName).toBe("John")
    expect(result.lastName).toBe("Doe")
    expect(result.email).toBe("john@example.com")
    expect(result.phone).toBe("555-1234")
  })

  it("handles empty input", () => {
    const result = parseFreeformContact("")

    expect(result.firstName).toBe("")
    expect(result.lastName).toBe("")
    expect(result.email).toBe("")
    expect(result.phone).toBe("")
  })

  it("handles comma format", () => {
    const result = parseFreeformContact("Doe, John")

    expect(result.firstName).toBe("John")
    expect(result.lastName).toBe("Doe")
  })
})
