import { describe, it, expect } from "vitest"
import { render, screen } from "@testing-library/react"
import { RecordStatusPills } from "../../../components/shared/RecordStatusPills"

describe("RecordStatusPills", () => {
  describe("logic", () => {
    it("renders nothing when showPills is false", () => {
      const { container } = render(
        <RecordStatusPills
          isNew={true}
          isNewToProject={true}
          hasChanges={true}
          showPills={false}
        />
      )
      expect(container.firstChild).toBeNull()
    })

    it("shows correct pills based on flags", () => {
      render(
        <RecordStatusPills
          isNew={true}
          isNewToProject={false}
          hasChanges={true}
        />
      )

      expect(screen.getByText("NEW")).toBeInTheDocument()
      expect(screen.queryByText("NEW TO PROJECT")).not.toBeInTheDocument()
      expect(screen.getByText("EDITED")).toBeInTheDocument()
    })
  })

  describe("snapshots", () => {
    it("renders NEW pill", () => {
      const { container } = render(
        <RecordStatusPills
          isNew={true}
          isNewToProject={false}
          hasChanges={false}
        />
      )
      expect(container).toMatchSnapshot()
    })

    it("renders NEW TO PROJECT pill", () => {
      const { container } = render(
        <RecordStatusPills
          isNew={false}
          isNewToProject={true}
          hasChanges={false}
        />
      )
      expect(container).toMatchSnapshot()
    })

    it("renders EDITED pill", () => {
      const { container } = render(
        <RecordStatusPills
          isNew={false}
          isNewToProject={false}
          hasChanges={true}
        />
      )
      expect(container).toMatchSnapshot()
    })

    it("renders no pills when showPills is false", () => {
      const { container } = render(
        <RecordStatusPills
          isNew={true}
          isNewToProject={true}
          hasChanges={true}
          showPills={false}
        />
      )
      expect(container).toMatchSnapshot()
    })
  })
})
