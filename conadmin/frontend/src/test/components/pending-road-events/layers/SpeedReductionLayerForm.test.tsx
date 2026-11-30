import { describe, it, expect } from "vitest"
import { render, screen, waitFor } from "@testing-library/react"
import userEvent from "@testing-library/user-event"
import { useForm } from "react-hook-form"
import { SpeedReductionLayerForm } from "../../../../components/road-sub-events/shared/layers/SpeedReductionLayerForm"
import { RoadSubEventFormValues } from "../../../../components/road-sub-events/shared/formTypes"

const TestWrapper: React.FC = () => {
  const methods = useForm<RoadSubEventFormValues>({
    defaultValues: {
      speedReductionLayer: {
        reducedSpeedLimitMph: undefined,
      },
    },
  })

  return (
    <form>
      <SpeedReductionLayerForm
        register={methods.register}
        errors={methods.formState.errors}
      />
    </form>
  )
}

describe("SpeedReductionLayerForm", () => {
  it("renders speed limit input field", () => {
    render(<TestWrapper />)

    expect(screen.getByLabelText("Speed Limit (mph)")).toBeInTheDocument()
  })

  it("accepts numeric input", async () => {
    render(<TestWrapper />)

    const input = screen.getByLabelText("Speed Limit (mph)")
    await userEvent.type(input, "45")

    await waitFor(() => {
      expect(input).toHaveValue(45)
    })
  })

  it("has correct input type", () => {
    render(<TestWrapper />)

    const input = screen.getByLabelText("Speed Limit (mph)")
    expect(input).toHaveAttribute("type", "number")
  })
})
