import { render, screen } from "@testing-library/react"
import { MemoryRouter } from "react-router-dom"
import { describe, expect, it } from "vitest"
import ResourceViewPage from "../../../components/shared/ResourceViewPage"

const renderPage = (props: { isLoading?: boolean; error?: unknown } = {}) =>
  render(
    <MemoryRouter>
      <ResourceViewPage
        backTo="/projects"
        backLabel="Back to Projects"
        title="View Project"
        isLoading={props.isLoading ?? false}
        error={props.error}>
        <div>Project details</div>
      </ResourceViewPage>
    </MemoryRouter>
  )

describe("ResourceViewPage", () => {
  it("renders its navigation, heading, and loaded content", () => {
    renderPage()

    expect(
      screen.getByRole("link", { name: /back to projects/i })
    ).toHaveAttribute("href", "/projects")
    expect(
      screen.getByRole("heading", { name: "View Project" })
    ).toBeInTheDocument()
    expect(screen.getByText("Project details")).toBeInTheDocument()
  })

  it("hides content while loading", () => {
    renderPage({ isLoading: true })
    expect(screen.getByRole("status")).toBeInTheDocument()
    expect(screen.queryByText("Project details")).not.toBeInTheDocument()
  })

  it("renders the error state instead of content", () => {
    renderPage({ error: new Error("failed") })
    expect(screen.getByText("Error loading data")).toBeInTheDocument()
    expect(screen.queryByText("Project details")).not.toBeInTheDocument()
  })
})
