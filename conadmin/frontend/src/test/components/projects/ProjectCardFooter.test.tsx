import { render, screen } from "@testing-library/react"
import { describe, it, expect, vi } from "vitest"
import ProjectCardFooter from "../../../components/projects/ProjectCardFooter"
import { ProjectGetDtoStatusEnum as ProjectStatusEnum } from "@client-api"
import { makeTown } from "../../fixtures"

describe("ProjectCardFooter", () => {
  it("renders 'No assigned towns' when none are provided", () => {
    render(
      <ProjectCardFooter
        status={ProjectStatusEnum.Active}
        districts={[]}
        towns={[]}
        startAt={new Date()}
        endAt={new Date()}
      />
    )
    expect(screen.getByText("No assigned towns")).toBeInTheDocument()
  })

  it("renders a single town name", () => {
    render(
      <ProjectCardFooter
        status={ProjectStatusEnum.Active}
        districts={[]}
        towns={[makeTown({ name: "Laramie" })]}
        startAt={new Date()}
        endAt={new Date()}
      />
    )
    expect(screen.getByText("Laramie")).toBeInTheDocument()
  })

  it("summarizes more than two towns correctly", () => {
    const towns = [
      makeTown({ id: 1, name: "Rawlins" }),
      makeTown({ id: 2, name: "Casper" }),
      makeTown({ id: 3, name: "Cheyenne" }),
      makeTown({ id: 4, name: "Laramie" }),
    ]
    render(
      <ProjectCardFooter
        status={ProjectStatusEnum.Active}
        districts={[]}
        towns={towns}
        startAt={new Date()}
        endAt={new Date()}
      />
    )
    expect(screen.getByText("Casper, Cheyenne + 2 more")).toBeInTheDocument()
  })

  it("shows district info when districts are passed", () => {
    const districts = [1, 2]
    render(
      <ProjectCardFooter
        status={ProjectStatusEnum.Active}
        districts={districts}
        towns={[]}
        startAt={new Date()}
        endAt={new Date()}
      />
    )
    expect(screen.getByText("District(s) 1, 2")).toBeInTheDocument()
  })

  it("renders no district info when districts are empty", () => {
    render(
      <ProjectCardFooter
        status={ProjectStatusEnum.Active}
        districts={[]}
        towns={[]}
        startAt={new Date()}
        endAt={new Date()}
      />
    )
    expect(screen.queryByText("District(s)")).not.toBeInTheDocument()
  })

  it("displays the formatted date range", () => {
    vi.spyOn(Date.prototype, "toLocaleDateString")
      .mockReturnValueOnce("DATE")
      .mockReturnValueOnce("DATE")
    render(
      <ProjectCardFooter
        status={ProjectStatusEnum.Active}
        districts={[]}
        towns={[]}
        startAt={new Date()}
        endAt={new Date()}
      />
    )
    expect(screen.getByText("DATE to DATE")).toBeInTheDocument()
  })

  it("renders a Suspended badge when status is Suspended", () => {
    render(
      <ProjectCardFooter
        status={ProjectStatusEnum.Suspended}
        districts={[]}
        towns={[]}
        startAt={new Date()}
        endAt={new Date()}
      />
    )
    const badge = screen.getByText("(Suspended)")
    expect(badge).toBeInTheDocument()
    expect(badge).toHaveClass("suspended-text")
  })

  it("renders an Overdue badge when end date is before today", () => {
    const startAt = new Date()
    const endAt = new Date()
    startAt.setDate(startAt.getDate() - 10)
    endAt.setDate(endAt.getDate() - 5)

    render(
      <ProjectCardFooter
        status={ProjectStatusEnum.Active}
        districts={[]}
        towns={[]}
        startAt={startAt}
        endAt={endAt}
      />
    )

    const badge = screen.getByText(`(Overdue, 5 days)`)
    expect(badge).toBeInTheDocument()
    expect(badge).toHaveClass("overdue-text")
  })

  it("does not render an Overdue badge when end date is today (same-day project)", () => {
    const startAt = new Date()
    startAt.setHours(0, 0, 0, 0)
    const endAt = new Date(startAt)

    render(
      <ProjectCardFooter
        status={ProjectStatusEnum.Active}
        districts={[]}
        towns={[]}
        startAt={startAt}
        endAt={endAt}
      />
    )

    expect(screen.queryByText(/Overdue/)).not.toBeInTheDocument()
  })

  it("renders a Planned badge when start date is after now", () => {
    const startAt = new Date()
    const endAt = new Date()
    startAt.setDate(startAt.getDate() + 5)
    endAt.setDate(endAt.getDate() + 10)

    render(
      <ProjectCardFooter
        status={ProjectStatusEnum.Active}
        districts={[]}
        towns={[]}
        startAt={startAt}
        endAt={endAt}
      />
    )
    const badge = screen.getByText("(Planned)")
    expect(badge).toBeInTheDocument()
    expect(badge).toHaveClass("active-text")
  })

  it("renders an Active badge when current date is between start and end", () => {
    const startAt = new Date()
    const endAt = new Date()
    startAt.setDate(startAt.getDate() - 5)
    endAt.setDate(endAt.getDate() + 5)

    render(
      <ProjectCardFooter
        status={ProjectStatusEnum.Active}
        districts={[]}
        towns={[]}
        startAt={startAt}
        endAt={endAt}
      />
    )

    const badge = screen.getByText("(Active, 5 days)")
    expect(badge).toBeInTheDocument()
    expect(badge).toHaveClass("active-text")
  })
})
