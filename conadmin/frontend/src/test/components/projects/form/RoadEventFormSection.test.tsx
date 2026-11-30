import { describe, it, expect, vi, beforeEach } from "vitest"
import { screen } from "@testing-library/react"
import { createRef } from "react"
import {
  RoadEventFormSection,
  RoadEventFormHandle,
} from "../../../../components/projects/form/RoadEventFormSection"
import { renderWithProviders } from "../../../test-utils/renderWithProviders"
import { makeRoadEventFormData } from "../../../fixtures"

// Mock the useRoadSubEvents hook
vi.mock("../../../../hooks/useRoadSubEvents", () => ({
  useRoadSubEvents: () => ({
    roadSubEvents: [],
    subEventStatuses: new Map(),
    handleAdd: vi.fn(),
    handleStatusChange: vi.fn(),
    prepareForSubmission: vi.fn(() => []),
  }),
}))

describe("RoadEventFormSection", () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe("Basic Rendering", () => {
    it("renders without crashing", () => {
      renderWithProviders(<RoadEventFormSection />)
      expect(screen.getByText("Work Zone Type")).toBeInTheDocument()
    })

    it("renders with initial values", () => {
      const initialValues = makeRoadEventFormData()
      renderWithProviders(
        <RoadEventFormSection initialValues={initialValues} />
      )
      expect(screen.getByText("Work Zone Type")).toBeInTheDocument()
    })
  })

  describe("Ref Handle", () => {
    it("exposes validate method", () => {
      const ref = createRef<RoadEventFormHandle>()
      renderWithProviders(<RoadEventFormSection ref={ref} />)

      expect(ref.current).toBeTruthy()
      expect(ref.current?.validate).toBeDefined()
      expect(typeof ref.current?.validate).toBe("function")
    })

    it("exposes getData method", () => {
      const ref = createRef<RoadEventFormHandle>()
      renderWithProviders(<RoadEventFormSection ref={ref} />)

      expect(ref.current).toBeTruthy()
      expect(ref.current?.getData).toBeDefined()
      expect(typeof ref.current?.getData).toBe("function")
    })

    it("getData returns form data", () => {
      const ref = createRef<RoadEventFormHandle>()
      const initialValues = makeRoadEventFormData()

      renderWithProviders(
        <RoadEventFormSection ref={ref} initialValues={initialValues} />
      )

      const data = ref.current?.getData()

      expect(data).toBeDefined()
      expect(data?.workZoneType).toBe("STATIC")
      expect(data?.roadSubEvents).toEqual([])
    })

    it("validate returns a Promise", async () => {
      const ref = createRef<RoadEventFormHandle>()
      renderWithProviders(<RoadEventFormSection ref={ref} />)

      const result = ref.current?.validate()
      expect(result).toBeInstanceOf(Promise)
    })
  })
})
