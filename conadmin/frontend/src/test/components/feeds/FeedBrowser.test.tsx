import { fireEvent, render, screen, within } from "@testing-library/react"
import { MemoryRouter } from "react-router-dom"
import { describe, expect, it, vi } from "vitest"
import FeedBrowser from "../../../components/feeds/FeedBrowser"
import type { FeedItem } from "../../../components/feeds/types"

vi.mock("../../../components/feeds/FeedMapLayers", () => ({
  default: ({ onSelect }: { onSelect: (id: string) => void }) => (
    <button type="button" onClick={() => onSelect("event-2")}>
      Select second item from map
    </button>
  ),
}))

const items: FeedItem[] = [
  {
    id: "event-1",
    title: "I-80 paving",
    subtitle: "I-80 • Laramie",
    geometry: { type: "Point", coordinates: [-105.5, 41.3] },
    searchText: "I-80 paving eastbound closure",
    summary: <span>I-80 summary</span>,
    details: <p>I-80 details</p>,
  },
  {
    id: "event-2",
    title: "US-30 bridge work",
    subtitle: "US-30 • Cheyenne",
    geometry: { type: "Point", coordinates: [-104.8, 41.1] },
    searchText: "US-30 bridge work",
    summary: <span>US-30 summary</span>,
    details: <p>US-30 details</p>,
  },
]

const renderBrowser = () =>
  render(
    <MemoryRouter initialEntries={["/feeds/live-map"]}>
      <FeedBrowser
        feedName="511 Live Map feed"
        itemLabel="map event"
        items={items}
        loading={false}
        error={null}
        refresh={vi.fn()}
        rawPath="/api/road-events/feeds/511-live-map"
      />
    </MemoryRouter>
  )

const getCard = (title: string) =>
  screen.getByRole("heading", { name: title, level: 4 }).closest("li")!

const getExpansionRegion = (title: string) =>
  getCard(title).querySelector('div[style*="grid-template-rows"]')

describe("FeedBrowser", () => {
  it("shows an item's custom details when selected", () => {
    renderBrowser()

    fireEvent.click(screen.getByRole("heading", { name: "I-80 paving" }))

    expect(getExpansionRegion("I-80 paving")).toHaveStyle(
      "grid-template-rows: 1fr"
    )
    const card = within(getCard("I-80 paving"))
    expect(card.getByText("I-80 details")).toBeInTheDocument()
  })

  it("filters across titles, subtitles, and search text", () => {
    renderBrowser()

    fireEvent.change(
      screen.getByPlaceholderText("Search 511 live map feed..."),
      {
        target: { value: "Cheyenne" },
      }
    )

    expect(
      screen.queryByRole("heading", { name: "I-80 paving" })
    ).not.toBeInTheDocument()
    expect(
      screen.getByRole("heading", { name: "US-30 bridge work" })
    ).toBeInTheDocument()
  })

  it("selects and expands an item when it is chosen on the map", () => {
    renderBrowser()

    fireEvent.click(screen.getByText("Select second item from map"))

    expect(getExpansionRegion("US-30 bridge work")).toHaveStyle(
      "grid-template-rows: 1fr"
    )
    expect(screen.getByText("US-30 details")).toBeInTheDocument()
  })
})
