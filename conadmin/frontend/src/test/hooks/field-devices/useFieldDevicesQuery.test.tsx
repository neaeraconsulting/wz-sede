import { describe, expect, it, vi, beforeEach, Mock } from "vitest"
import { useFieldDevicesQuery } from "../../../hooks/field-devices/useFieldDevicesQuery"
import { renderHookWithProviders } from "../../test-utils"
import { makeFieldDevice } from "../../fixtures"

vi.mock("../../../hooks/useRemoteData", () => ({
  useRemoteData: vi.fn(() => ({
    data: [],
    loading: false,
    error: null,
    refetch: vi.fn(),
  })),
}))

import { useRemoteData } from "../../../hooks/useRemoteData"

const mockUseRemoteData = useRemoteData as Mock

describe("useFieldDevicesQuery", () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mockUseRemoteData.mockReturnValue({
      data: [],
      loading: false,
      error: null,
      refetch: vi.fn(),
    })
  })

  it("returns expected structure", () => {
    const { result } = renderHookWithProviders(() => useFieldDevicesQuery())

    expect(result.current).toHaveProperty("devices")
    expect(result.current).toHaveProperty("availableModels")
    expect(result.current).toHaveProperty("loading")
    expect(result.current).toHaveProperty("error")
    expect(result.current).toHaveProperty("refetch")
  })

  it("returns empty devices when no data", () => {
    const { result } = renderHookWithProviders(() => useFieldDevicesQuery())

    expect(result.current.devices).toEqual([])
    expect(result.current.availableModels).toEqual([])
  })

  it("filters devices by search query", () => {
    const devices = [
      makeFieldDevice({ id: "1", name: "Alpha Device" }),
      makeFieldDevice({ id: "2", name: "Beta Device" }),
      makeFieldDevice({ id: "3", name: "Gamma Device" }),
    ]
    mockUseRemoteData.mockReturnValue({
      data: devices,
      loading: false,
      error: null,
      refetch: vi.fn(),
    })

    const { result } = renderHookWithProviders(() =>
      useFieldDevicesQuery({ searchQuery: "beta" })
    )

    expect(result.current.devices).toHaveLength(1)
    expect(result.current.devices[0].name).toBe("Beta Device")
  })

  it("filters devices by model", () => {
    const devices = [
      makeFieldDevice({ id: "1", name: "Device 1", model: "ModelA" }),
      makeFieldDevice({ id: "2", name: "Device 2", model: "ModelB" }),
      makeFieldDevice({ id: "3", name: "Device 3", model: "ModelA" }),
    ]
    mockUseRemoteData.mockReturnValue({
      data: devices,
      loading: false,
      error: null,
      refetch: vi.fn(),
    })

    const { result } = renderHookWithProviders(() =>
      useFieldDevicesQuery({ models: ["ModelA"] })
    )

    expect(result.current.devices).toHaveLength(2)
    expect(result.current.devices.every((d) => d.model === "ModelA")).toBe(true)
  })

  it("sorts devices by name", () => {
    const devices = [
      makeFieldDevice({ id: "1", name: "Zebra" }),
      makeFieldDevice({ id: "2", name: "Alpha" }),
      makeFieldDevice({ id: "3", name: "Beta" }),
    ]
    mockUseRemoteData.mockReturnValue({
      data: devices,
      loading: false,
      error: null,
      refetch: vi.fn(),
    })

    const { result } = renderHookWithProviders(() =>
      useFieldDevicesQuery({ sortBy: "name" })
    )

    expect(result.current.devices[0].name).toBe("Alpha")
    expect(result.current.devices[1].name).toBe("Beta")
    expect(result.current.devices[2].name).toBe("Zebra")
  })

  it("extracts unique available models", () => {
    const devices = [
      makeFieldDevice({ id: "1", model: "ModelA" }),
      makeFieldDevice({ id: "2", model: "ModelB" }),
      makeFieldDevice({ id: "3", model: "ModelA" }),
    ]
    mockUseRemoteData.mockReturnValue({
      data: devices,
      loading: false,
      error: null,
      refetch: vi.fn(),
    })

    const { result } = renderHookWithProviders(() => useFieldDevicesQuery())

    expect(result.current.availableModels).toHaveLength(2)
    expect(result.current.availableModels).toContain("ModelA")
    expect(result.current.availableModels).toContain("ModelB")
  })

  it("passes enabled option to useRemoteData", () => {
    renderHookWithProviders(() => useFieldDevicesQuery({ enabled: false }))

    expect(mockUseRemoteData).toHaveBeenCalledWith(expect.any(Function), {
      enabled: false,
    })
  })
})
