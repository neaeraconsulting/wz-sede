import { describe, it, expect } from "vitest"
import { render, screen } from "@testing-library/react"
import { useForm } from "react-hook-form"
import { ScheduleForm } from "../../../../components/pending-road-events/form/ScheduleForm"
import type { RoadEventPutDto as RoadEventFormData } from "@client-api"

const TestWrapper: React.FC = () => {
  const methods = useForm<RoadEventFormData>({
    defaultValues: {
      roadEventRecurrence: {
        startDate: undefined,
        endDate: undefined,
        startTime: undefined,
        endTime: undefined,
        sunday: false,
        monday: false,
        tuesday: false,
        wednesday: false,
        thursday: false,
        friday: false,
        saturday: false,
      },
    },
  })

  return (
    <form>
      <ScheduleForm control={methods.control} setValue={methods.setValue} />
    </form>
  )
}

describe("ScheduleForm", () => {
  it("renders the Schedule heading", () => {
    render(<TestWrapper />)
    expect(screen.getByText("Schedule")).toBeInTheDocument()
  })

  it("renders Start Date field", () => {
    render(<TestWrapper />)
    expect(screen.getByText("Start Date")).toBeInTheDocument()
  })

  it("renders End Date field", () => {
    render(<TestWrapper />)
    expect(screen.getByText("End Date")).toBeInTheDocument()
  })

  it("renders Days of Week multi-select field", () => {
    render(<TestWrapper />)

    expect(screen.getByText("Days of Week")).toBeInTheDocument()
  })

  it("renders Start Time field", () => {
    render(<TestWrapper />)
    expect(screen.getByText("Start Time")).toBeInTheDocument()
  })

  it("renders End Time field", () => {
    render(<TestWrapper />)
    expect(screen.getByText("End Time")).toBeInTheDocument()
  })

  it("renders all required date and time picker fields", () => {
    render(<TestWrapper />)

    const dateTimeFields = ["Start Date", "End Date", "Start Time", "End Time"]
    dateTimeFields.forEach((field) => {
      expect(screen.getByText(field)).toBeInTheDocument()
    })
  })
})
