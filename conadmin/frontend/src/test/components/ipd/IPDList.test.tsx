import { describe, it, expect, vi, beforeEach } from "vitest"
import { screen, act } from "@testing-library/react"
import { IpdProjectControllerApi as IpdApi } from "@client-api"
import { useIpdProjects } from "../../../hooks/useIpdProjects"
import { renderWithProviders } from "../../test-utils"

// A component that just uses the hook and renders its state
// No need to pull in renderHooks just for this
const TestComponent = ({
  pageIndex,
  pageSize,
  sorting,
  filter,
}: {
  pageIndex: number
  pageSize: number
  sorting: string[]
  filter: string
}) => {
  const { data, totalPages, totalCount, loading, error } = useIpdProjects({
    pageIndex,
    pageSize,
    sorting,
    filter,
  })

  return (
    <div>
      {loading && <span data-testid="loading">Loading…</span>}
      {error && <span data-testid="error">Error: {error.message}</span>}
      <div data-testid="data">Data: {JSON.stringify(data)}</div>
      <div data-testid="pages">TotalPages: {totalPages}</div>
      <div data-testid="count">TotalCount: {totalCount}</div>
    </div>
  )
}

describe("useIpdProjects", () => {
  beforeEach(() => {
    vi.restoreAllMocks()
  })

  it("is successful when pageIndex < totalPages", async () => {
    vi.spyOn(IpdApi.prototype, "listIpdProjects").mockResolvedValue({
      content: [{ id: 1, projectName: "Test Project" }],
      page: {
        totalPages: 3,
        totalElements: 42,
      },
    })

    await act(async () => {
      renderWithProviders(
        <TestComponent
          pageIndex={1}
          pageSize={10}
          sorting={["name,asc"]}
          filter="foo"
        />
      )
    })

    expect(screen.queryByTestId("loading")).toBeNull()
    expect(screen.queryByTestId("error")).toBeNull()
    expect(screen.getByTestId("data").textContent).toContain('"id":1')
    expect(screen.getByTestId("pages").textContent).toBe("TotalPages: 3")
    expect(screen.getByTestId("count").textContent).toBe("TotalCount: 42")
  })

  it("empties data when pageIndex >= totalPages", async () => {
    vi.spyOn(IpdApi.prototype, "listIpdProjects").mockResolvedValue({
      content: [{ id: 1, projectName: "Test Project" }],
      page: {
        totalPages: 2,
        totalElements: 7,
      },
    })

    await act(async () => {
      renderWithProviders(
        <TestComponent pageIndex={5} pageSize={10} sorting={[]} filter="" />
      )
    })

    expect(screen.queryByTestId("loading")).toBeNull()
    expect(screen.queryByTestId("error")).toBeNull()
    expect(screen.getByTestId("data").textContent).toBe("Data: []")
    expect(screen.getByTestId("pages").textContent).toBe("TotalPages: 2")
    expect(screen.getByTestId("count").textContent).toBe("TotalCount: 7")
  })

  it("errors when API call fails", async () => {
    vi.spyOn(IpdApi.prototype, "listIpdProjects").mockRejectedValue(
      new Error("Boom!")
    )
    await act(async () => {
      renderWithProviders(
        <TestComponent pageIndex={0} pageSize={5} sorting={[]} filter="bar" />
      )
    })

    expect(screen.queryByTestId("loading")).toBeNull()
    expect(screen.getByTestId("error").textContent).toBe("Error: Boom!")
    expect(screen.getByTestId("data").textContent).toBe("Data: []")
    expect(screen.getByTestId("pages").textContent).toBe("TotalPages: 0")
    expect(screen.getByTestId("count").textContent).toBe("TotalCount: 0")
  })

  it("exposes a loading state while fetch is in flight", async () => {
    let resolveFetch: (
      value: Awaited<ReturnType<IpdApi["listIpdProjects"]>>
    ) => void
    const fetchPromise = new Promise<
      Awaited<ReturnType<IpdApi["listIpdProjects"]>>
    >((res) => {
      resolveFetch = res
    })
    vi.spyOn(IpdApi.prototype, "listIpdProjects").mockReturnValue(fetchPromise)
    renderWithProviders(
      <TestComponent
        pageIndex={0}
        pageSize={5}
        sorting={[]}
        filter="loading-test"
      />
    )
    expect(screen.getByTestId("loading")).toBeInTheDocument()

    await act(async () => {
      resolveFetch!({
        content: [],
        page: {
          totalPages: 1,
          totalElements: 0,
        },
      })
    })
    expect(screen.queryByTestId("loading")).toBeNull()
  })
})
