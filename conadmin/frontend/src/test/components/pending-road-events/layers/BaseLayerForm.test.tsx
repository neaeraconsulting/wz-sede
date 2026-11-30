import { describe, it, expect } from "vitest"
import { render, screen } from "@testing-library/react"
import { useForm } from "react-hook-form"
import { BaseLayerForm } from "../../../../components/road-sub-events/shared/layers/BaseLayerForm"
import { RoadSubEventFormValues } from "../../../../components/road-sub-events/shared/formTypes"

const TestWrapper: React.FC = () => {
  const methods = useForm<RoadSubEventFormValues>({
    defaultValues: {
      baseLayer: {
        vehicleImpact: undefined,
        roadSurfaceType: undefined,
        lanes: [],
      },
    },
  })

  return (
    <form>
      <BaseLayerForm
        control={methods.control}
        errors={methods.formState.errors}
      />
    </form>
  )
}

describe("BaseLayerForm", () => {
  it("renders vehicle impact select field", () => {
    render(<TestWrapper />)

    expect(screen.getByLabelText("Vehicle Impact")).toBeInTheDocument()
  })

  it("renders road surface type select field", () => {
    render(<TestWrapper />)

    expect(screen.getByLabelText("Road Surface Type")).toBeInTheDocument()
  })

  it("renders lanes section", () => {
    render(<TestWrapper />)

    expect(screen.getByText("Lanes")).toBeInTheDocument()
  })
})
