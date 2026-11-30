import { render } from "@testing-library/react"
import { describe, it, expect } from "vitest"
import ProjectStatusCircle from "../../../components/projects/ProjectStatusCircle"
import { ProjectGetDtoStatusEnum as ProjectStatusEnum } from "@client-api"

const DUMMY_DATE = new Date()

describe("ProjectStatusCircle", () => {
  it("shows a green circle for Active", () => {
    const { container } = render(
      <ProjectStatusCircle
        status={ProjectStatusEnum.Active}
        startAt={DUMMY_DATE}
        endAt={DUMMY_DATE}
      />
    )
    const span = container.querySelector("span")!
    expect(span).toHaveClass("h-3", "w-3", "rounded-full", "active-status")
  })

  it("shows a red circle for Suspended", () => {
    const { container } = render(
      <ProjectStatusCircle
        status={ProjectStatusEnum.Suspended}
        startAt={DUMMY_DATE}
        endAt={DUMMY_DATE}
      />
    )
    const span = container.querySelector("span")!
    expect(span).toHaveClass("h-3", "w-3", "rounded-full", "bg-gray-450")
  })

  it("falls back to gray for any other status", () => {
    const { container } = render(
      <ProjectStatusCircle
        status={"__MYSTERY__" as unknown as ProjectStatusEnum}
        startAt={DUMMY_DATE}
        endAt={DUMMY_DATE}
      />
    )
    const span = container.querySelector("span")!
    expect(span).toHaveClass("h-3", "w-3", "rounded-full", "bg-gray-500")
  })
})
