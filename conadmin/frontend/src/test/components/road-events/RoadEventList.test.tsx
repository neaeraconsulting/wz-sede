import { screen } from "@testing-library/react"
import { describe, expect, it, vi } from "vitest"
import RoadEventList from "../../../components/road-events/RoadEventList"
import { renderWithProviders } from "../../test-utils"

vi.mock("../../../components/road-events/RoadEventCard", () => ({
  default: () => <li data-testid="road-event-card" />,
}))
vi.mock("../../../components/road-events/RoadEventFilterPopover", () => ({
  RoadEventFilterPopover: () => null,
}))
vi.mock("../../../components/shared/SortSelect", () => ({
  SortSelect: () => null,
}))
vi.mock("../../../components/shared/SimplePagination", () => ({
  default: () => null,
}))
vi.mock("../../../components/shared/TabNavigation", () => ({
  default: () => null,
}))

describe("RoadEventList authorization", () => {
  it("offers creation to an editor when the list is empty", () => {
    renderWithProviders(<RoadEventList />, {
      roadEventsCtx: { roadEvents: [], totalElements: 0 },
    })

    expect(
      screen.getByRole("button", { name: /create new road event/i })
    ).toBeInTheDocument()
  })

  it("does not offer creation to a read-only user", () => {
    renderWithProviders(<RoadEventList />, {
      roadEventsCtx: { roadEvents: [], totalElements: 0 },
      userCtx: { canEdit: false, roles: [] },
    })

    expect(
      screen.queryByRole("button", { name: /create new road event/i })
    ).not.toBeInTheDocument()
  })
})
