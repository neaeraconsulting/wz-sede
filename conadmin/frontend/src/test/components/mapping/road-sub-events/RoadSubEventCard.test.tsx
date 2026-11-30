import { screen, fireEvent } from "@testing-library/react"
import { describe, it, expect, beforeEach, vi } from "vitest"
import RoadSubEventCard, {
  RoadSubEventCardProps,
} from "../../../../components/road-sub-events/RoadSubEventCard"
import { ExpandableCardProps } from "../../../../components/shared/ExpandableCard"
import { makeRoadSubEventFormData } from "../../../fixtures"
import { renderWithProviders } from "../../../test-utils"
import { SubEventFormStatus } from "../../../../utils/road-sub-event/types"

// Mock ExpandableCard so we can inspect summary, actions, and children
vi.mock("../../../../components/shared/ExpandableCard", () => {
  return {
    default: ({ summary, actions, children }: ExpandableCardProps) => (
      <div>
        <div data-testid="summary">{summary}</div>
        <div data-testid="actions">{actions}</div>
        <div data-testid="content">{children}</div>
      </div>
    ),
  }
})

describe("RoadSubEventCard", () => {
  const baseEvent = makeRoadSubEventFormData({
    id: 1,
    milePostStart: 10,
    milePostEnd: 20,
    commonRouteNames: ["Road A"],
  })
  let onDelete: ReturnType<typeof vi.fn>
  let onSave: ReturnType<typeof vi.fn>
  let onCardToggle: ReturnType<typeof vi.fn>
  let props: RoadSubEventCardProps

  beforeEach(() => {
    onDelete = vi.fn()
    onSave = vi.fn()
    onCardToggle = vi.fn()
    props = {
      subEvent: baseEvent,
      subEventKey: "1",
      status: SubEventFormStatus.unchanged,
      onDelete,
      onSave,
      onCardToggle,
    }
  })

  it("renders the provided locationName and mileposts", () => {
    renderWithProviders(<RoadSubEventCard {...props} />)
    const summary = screen.getByTestId("summary")
    expect(summary).toHaveTextContent("Road A")
    expect(summary).toHaveTextContent("10 to 20")
  })

  it("falls back to route if no locationName", () => {
    renderWithProviders(
      <RoadSubEventCard {...props} subEvent={{ ...baseEvent, route: "test" }} />
    )
    expect(screen.getByTestId("summary")).toHaveTextContent("test")
  })

  it("calls onDelete when DELETE button is clicked", () => {
    renderWithProviders(<RoadSubEventCard {...props} />)
    const deleteBtn = screen.getByTestId("actions").querySelector("button")!
    expect(deleteBtn).toHaveTextContent("DELETE")
    fireEvent.click(deleteBtn)
    expect(onDelete).toHaveBeenCalledOnce()
  })
})
