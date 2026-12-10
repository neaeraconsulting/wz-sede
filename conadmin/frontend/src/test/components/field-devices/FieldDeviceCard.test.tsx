import { render, screen } from "@testing-library/react"
import { describe, expect, it } from "vitest"
import FieldDeviceCard from "../../../components/field-devices/FieldDeviceCard"
import { makeFieldDevice } from "../../fixtures"

describe("FieldDeviceCard", () => {
  it("renders device name", () => {
    const device = makeFieldDevice({ name: "Test Device" })
    render(<FieldDeviceCard device={device} />)

    expect(screen.getByText("Test Device")).toBeInTheDocument()
  })

  it("renders device location when provided", () => {
    const device = makeFieldDevice({
      geoJSON: {
        type: "Point",
        coordinates: [-105.123436, 41.567836],
      },
    })
    render(<FieldDeviceCard device={device} />)

    expect(screen.getByText("41.5678, -105.1234")).toBeInTheDocument()
  })

  it("renders device details", () => {
    const device = makeFieldDevice({
      firmwareVersion: "v2.1.0",
      model: "Model-X",
      serialNumber: "SN-123",
    })
    render(<FieldDeviceCard device={device} />)

    expect(screen.getByText(/v2\.1\.0/)).toBeInTheDocument()
    expect(screen.getByText(/Model-X/)).toBeInTheDocument()
    expect(screen.getByText(/SN-123/)).toBeInTheDocument()
  })

  it("renders actions when provided", () => {
    const device = makeFieldDevice()
    const actions = <button>Remove</button>
    render(<FieldDeviceCard device={device} actions={actions} />)

    expect(screen.getByText("Remove")).toBeInTheDocument()
  })
})
