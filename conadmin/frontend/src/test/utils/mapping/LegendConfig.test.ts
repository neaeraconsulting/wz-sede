import { describe, it, expect } from "vitest"
import {
  ROAD_EVENT_LEGEND,
  DEVICE_STATUS_LEGEND,
  DEVICE_TYPE_LEGEND,
} from "../../../utils/mapping/LegendConfig"

describe("LegendConfig", () => {
  it("ROAD_EVENT_LEGEND matches snapshot", () => {
    expect(ROAD_EVENT_LEGEND).toMatchSnapshot()
  })

  it("DEVICE_STATUS_LEGEND matches snapshot", () => {
    expect(DEVICE_STATUS_LEGEND).toMatchSnapshot()
  })

  it("DEVICE_TYPE_LEGEND matches snapshot", () => {
    expect(DEVICE_TYPE_LEGEND).toMatchSnapshot()
  })
})
