import { screen } from "@testing-library/react"
import { describe, expect, it, vi, beforeEach, Mock } from "vitest"
import userEvent from "@testing-library/user-event"

vi.mock("../../../components/shared/Loader", () => ({
  default: ({ isLoading }: { isLoading: boolean }) =>
    isLoading ? <span data-testid="loader-mock" /> : null,
}))
vi.mock("../../../components/shared/StateMessage", () => ({
  default: ({
    title,
    children,
  }: {
    title: string
    children?: React.ReactNode
  }) => (
    <span data-testid="state-message-mock">
      {title}
      {children}
    </span>
  ),
}))
vi.mock("../../../components/pending-road-events/PendingRoadEventCard", () => ({
  default: ({ onRejectSuccess }: { onRejectSuccess?: () => void }) => (
    <button
      data-testid="pending-road-event-card-mock"
      onClick={onRejectSuccess}
    />
  ),
}))
vi.mock("../../../components/shared/TabNavigation", () => ({
  default: () => <span data-testid="tab-navigation-mock" />,
}))

vi.mock("../../../hooks/pending-road-events/usePendingRoadEventsQuery")
vi.mock("../../../hooks/pending-road-events/usePendingRoadEventQueryParams")

import PendingRoadEventList from "../../../components/pending-road-events/PendingRoadEventList"
import { makePendingRoadEvent } from "../../fixtures"
import { renderWithProviders } from "../../test-utils"
import { usePendingRoadEventsQuery } from "../../../hooks/pending-road-events/usePendingRoadEventsQuery"
import { usePendingRoadEventQueryParams } from "../../../hooks/pending-road-events/usePendingRoadEventQueryParams"

const mockUsePendingRoadEventsQuery = usePendingRoadEventsQuery as Mock
const mockUsePendingRoadEventQueryParams =
  usePendingRoadEventQueryParams as Mock

const defaultQueryParams = {
  params: {
    search: "",
    sort: "name",
    statuses: [],
    workZoneTypes: [],
    workTypes: [],
    updateSourceTypes: [],
  },
  update: vi.fn(),
  reset: vi.fn(),
}

const defaultQueryResult = {
  pendingRoadEvents: [],
  totalCount: 0,
  loading: false,
  error: null,
  refetch: vi.fn(),
}

describe("PendingRoadEventList", () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mockUsePendingRoadEventQueryParams.mockReturnValue(defaultQueryParams)
    mockUsePendingRoadEventsQuery.mockReturnValue(defaultQueryResult)
  })

  it("calls usePendingRoadEventsQuery with params from usePendingRoadEventQueryParams", () => {
    renderWithProviders(<PendingRoadEventList />)
    expect(mockUsePendingRoadEventsQuery).toHaveBeenCalledWith({
      searchQuery: "",
      sortBy: "name",
      statuses: [],
      workZoneTypes: [],
      workTypes: [],
      updateSourceTypes: [],
    })
  })

  it("displays loading component when loading is true", () => {
    mockUsePendingRoadEventsQuery.mockReturnValue({
      ...defaultQueryResult,
      loading: true,
    })
    renderWithProviders(<PendingRoadEventList />)
    expect(screen.getByTestId("loader-mock")).toBeInTheDocument()
  })

  it("does not display loading component when loading is false", () => {
    renderWithProviders(<PendingRoadEventList />)
    expect(screen.queryByTestId("loader-mock")).not.toBeInTheDocument()
  })

  it("displays error message when there is an error", () => {
    mockUsePendingRoadEventsQuery.mockReturnValue({
      ...defaultQueryResult,
      error: new Error("Failed to load road events"),
    })
    renderWithProviders(<PendingRoadEventList />)
    expect(screen.getByTestId("state-message-mock")).toBeInTheDocument()
    expect(screen.getByText("Something Went Wrong!")).toBeInTheDocument()
  })

  it("renders PendingRoadEventCard for each road event", () => {
    mockUsePendingRoadEventsQuery.mockReturnValue({
      ...defaultQueryResult,
      pendingRoadEvents: [makePendingRoadEvent(), makePendingRoadEvent()],
    })
    renderWithProviders(<PendingRoadEventList />)
    expect(screen.getAllByTestId("pending-road-event-card-mock")).toHaveLength(
      2
    )
  })

  it("renders an invalid data row for null pending road events", () => {
    mockUsePendingRoadEventsQuery.mockReturnValue({
      ...defaultQueryResult,
      pendingRoadEvents: [null],
    })

    renderWithProviders(<PendingRoadEventList />)

    expect(screen.getByText("Invalid Road Event Data")).toBeInTheDocument()
  })

  it('displays "You\'re All Caught Up!" message when there are no road events and no search query', () => {
    renderWithProviders(<PendingRoadEventList />)
    expect(screen.getByText("You're All Caught Up!")).toBeInTheDocument()
  })

  it("displays search empty state when no results match search", () => {
    mockUsePendingRoadEventQueryParams.mockReturnValue({
      ...defaultQueryParams,
      params: { ...defaultQueryParams.params, search: "test query" },
    })
    renderWithProviders(<PendingRoadEventList />)
    expect(
      screen.getByText("No Pending Road Events Match Your Search!")
    ).toBeInTheDocument()
  })

  it("displays filter empty state when no results match filters", () => {
    mockUsePendingRoadEventQueryParams.mockReturnValue({
      ...defaultQueryParams,
      params: { ...defaultQueryParams.params, statuses: ["ACTIVE"] },
    })
    renderWithProviders(<PendingRoadEventList />)
    expect(
      screen.getByText("No Pending Road Events Match Your Search!")
    ).toBeInTheDocument()
  })

  it("renders search input", () => {
    renderWithProviders(<PendingRoadEventList />)
    const searchInput = screen.getByPlaceholderText(
      "Search pending road events..."
    )
    expect(searchInput).toBeInTheDocument()
  })

  it("renders sort dropdown", () => {
    renderWithProviders(<PendingRoadEventList />)
    const sortSelect = screen.getByRole("combobox", { name: /sort/i })
    expect(sortSelect).toBeInTheDocument()
  })

  it("updates search when typing in search box", async () => {
    const user = userEvent.setup()
    const mockUpdate = vi.fn()
    mockUsePendingRoadEventQueryParams.mockReturnValue({
      ...defaultQueryParams,
      update: mockUpdate,
    })

    renderWithProviders(<PendingRoadEventList />)
    const searchInput = screen.getByPlaceholderText(
      "Search pending road events..."
    )
    await user.type(searchInput, "test")

    expect(mockUpdate).toHaveBeenCalled()
  })

  it("updates sort when selecting a different option", async () => {
    const user = userEvent.setup()
    const mockUpdate = vi.fn()
    mockUsePendingRoadEventQueryParams.mockReturnValue({
      ...defaultQueryParams,
      update: mockUpdate,
    })

    renderWithProviders(<PendingRoadEventList />)
    const sortSelect = screen.getByRole("combobox", { name: /sort/i })
    await user.selectOptions(sortSelect, "startDate")

    expect(mockUpdate).toHaveBeenCalledWith({ sort: "startDate" })
  })

  it("renders tab navigation component", () => {
    renderWithProviders(<PendingRoadEventList />)
    expect(screen.getByTestId("tab-navigation-mock")).toBeInTheDocument()
  })

  it("calls refetch when a card triggers onRejectSuccess", async () => {
    const user = userEvent.setup()
    const mockRefetch = vi.fn()
    mockUsePendingRoadEventsQuery.mockReturnValue({
      ...defaultQueryResult,
      pendingRoadEvents: [makePendingRoadEvent()],
      refetch: mockRefetch,
    })

    renderWithProviders(<PendingRoadEventList />)

    await user.click(screen.getByTestId("pending-road-event-card-mock"))

    expect(mockRefetch).toHaveBeenCalledOnce()
  })
})
