import { render, screen } from "@testing-library/react"
import { describe, expect, it } from "vitest"
import DetailField from "../../../components/shared/DetailField"

describe("DetailField", () => {
  it("renders block, inline, and empty values consistently", () => {
    const { container } = render(
      <div>
        <DetailField label="Description">Bridge repair</DetailField>
        <DetailField label="Status" inline>
          Active
        </DetailField>
        <DetailField label="District" />
      </div>
    )

    expect(screen.getByText("Bridge repair")).toBeInTheDocument()
    expect(screen.getByText("Active")).toBeInTheDocument()
    expect(screen.getByText("—")).toBeInTheDocument()
    expect(container.firstChild).toMatchSnapshot()
  })
})
