import { act } from "@testing-library/react"
import { describe, expect, it } from "vitest"
import { useFieldDeviceQueryParams } from "../../../hooks/field-devices/useFieldDeviceQueryParams"
import { renderHookWithProviders } from "../../test-utils"

describe("useFieldDeviceQueryParams", () => {
  it("returns default values when no URL params", () => {
    const { result } = renderHookWithProviders(() =>
      useFieldDeviceQueryParams()
    )

    expect(result.current.params).toEqual({
      sort: "lastUpdated",
      search: "",
      models: [],
      types: [],
      statuses: [],
    })
  })

  it("parses URL params correctly", () => {
    const { result } = renderHookWithProviders(
      () => useFieldDeviceQueryParams(),
      { initialRoute: "/?sort=lastUpdated&search=test&models=Model1,Model2" }
    )

    expect(result.current.params.sort).toBe("lastUpdated")
    expect(result.current.params.search).toBe("test")
    expect(result.current.params.models).toEqual(["Model1", "Model2"])
  })

  it("updates params via update function", () => {
    const { result } = renderHookWithProviders(() =>
      useFieldDeviceQueryParams()
    )

    act(() => {
      result.current.update({ search: "new search" })
    })

    expect(result.current.params.search).toBe("new search")
  })

  it("resets params via reset function", () => {
    const { result } = renderHookWithProviders(
      () => useFieldDeviceQueryParams(),
      { initialRoute: "/?sort=lastUpdated&search=test" }
    )

    expect(result.current.params.search).toBe("test")

    act(() => {
      result.current.reset()
    })

    expect(result.current.params).toEqual({
      sort: "lastUpdated",
      search: "",
      models: [],
      types: [],
      statuses: [],
    })
  })

  it("parses array params for types and statuses", () => {
    const { result } = renderHookWithProviders(
      () => useFieldDeviceQueryParams(),
      { initialRoute: "/?types=ARROW_BOARD,MESSAGE_SIGN&statuses=ACTIVE" }
    )

    expect(result.current.params.types).toEqual(["ARROW_BOARD", "MESSAGE_SIGN"])
    expect(result.current.params.statuses).toEqual(["ACTIVE"])
  })
})
