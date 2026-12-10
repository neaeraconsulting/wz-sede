import { describe, it, expect } from "vitest"
import { render, screen } from "@testing-library/react"
import userEvent from "@testing-library/user-event"
import { useForm } from "react-hook-form"
import { WorkerPresenceLayerForm } from "../../../../components/road-sub-events/shared/layers/WorkerPresenceLayerForm"
import { RoadSubEventFormValues } from "../../../../components/road-sub-events/shared/formTypes"

const TestWrapper: React.FC = () => {
  const methods = useForm<RoadSubEventFormValues>({
    defaultValues: {
      workerPresenceLayer: {
        areWorkersPresent: false,
      },
    },
  })

  return (
    <form>
      <WorkerPresenceLayerForm
        register={methods.register}
        errors={methods.formState.errors}
        control={methods.control}
      />
    </form>
  )
}

describe("WorkerPresenceLayerForm", () => {
  it("renders workers present checkbox", () => {
    render(<TestWrapper />)

    expect(screen.getByLabelText("Workers are present")).toBeInTheDocument()
  })

  it("renders all form fields", () => {
    render(<TestWrapper />)

    expect(screen.getByLabelText("Workers are present")).toBeInTheDocument()
    expect(screen.getByText("Confidence Level")).toBeInTheDocument()
    expect(screen.getByText("Presence Type")).toBeInTheDocument()
    expect(screen.getByText("Detection Method")).toBeInTheDocument()
    expect(screen.getByText("Last Confirmed")).toBeInTheDocument()
  })

  it("allows checkbox interaction", async () => {
    render(<TestWrapper />)

    const checkbox = screen.getByLabelText("Workers are present")
    expect(checkbox).not.toBeChecked()

    await userEvent.click(checkbox)
    expect(checkbox).toBeChecked()
  })

  it("allows radio button interaction", async () => {
    render(<TestWrapper />)

    const highRadio = screen.getByLabelText("High")
    expect(highRadio).not.toBeChecked()

    await userEvent.click(highRadio)
    expect(highRadio).toBeChecked()
  })
})
