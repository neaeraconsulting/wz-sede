import { render, screen } from "@testing-library/react"
import { describe, expect, it, vi } from "vitest"
import userEvent from "@testing-library/user-event"
import SimplePagination from "../../../components/shared/SimplePagination"

// Mock react-icons
vi.mock("react-icons/bi", () => ({
  BiChevronLeft: () => <span>←</span>,
  BiChevronRight: () => <span>→</span>,
  BiChevronsLeft: () => <span>⇤</span>,
  BiChevronsRight: () => <span>⇥</span>,
}))

vi.mock("react-icons/rx", () => ({
  RxDividerVertical: () => <span>|</span>,
}))

describe("SimplePagination", () => {
  const defaultProps = {
    currentPage: 0,
    totalPages: 5,
    totalCount: 50,
    pageSize: 10,
    onPageChange: vi.fn(),
  }

  it("renders null when totalCount is 0", () => {
    const { container } = render(
      <SimplePagination {...defaultProps} totalCount={0} />
    )
    expect(container.firstChild).toBeNull()
  })

  it("displays correct item count with default label", () => {
    render(<SimplePagination {...defaultProps} />)
    expect(screen.getByText("Showing 1 to 10 of 50 items")).toBeInTheDocument()
  })

  it("calculates pagination correctly", () => {
    render(<SimplePagination {...defaultProps} currentPage={1} />)
    expect(screen.getByText("Showing 11 to 20 of 50 items")).toBeInTheDocument()
  })

  it("calls onPageChange when buttons clicked", async () => {
    const user = userEvent.setup()
    const onPageChange = vi.fn()

    render(
      <SimplePagination
        {...defaultProps}
        currentPage={2}
        onPageChange={onPageChange}
      />
    )

    await user.click(screen.getByLabelText("Go to first page"))
    expect(onPageChange).toHaveBeenCalledWith(0)
  })

  it("renders page numbers", () => {
    render(<SimplePagination {...defaultProps} />)

    expect(screen.getByText("1")).toBeInTheDocument()
    expect(screen.getByText("2")).toBeInTheDocument()
  })

  it("disables buttons appropriately", () => {
    render(<SimplePagination {...defaultProps} currentPage={0} />)

    expect(screen.getByLabelText("Go to first page")).toBeDisabled()
    expect(screen.getByLabelText("Go to previous page")).toBeDisabled()
  })

  it("disables next and last buttons on last page", () => {
    render(<SimplePagination {...defaultProps} currentPage={4} />)

    expect(screen.getByLabelText("Go to next page")).toBeDisabled()
    expect(screen.getByLabelText("Go to last page")).toBeDisabled()
  })

  it("uses custom itemLabel when provided", () => {
    render(<SimplePagination {...defaultProps} itemLabel="projects" />)
    expect(
      screen.getByText("Showing 1 to 10 of 50 projects")
    ).toBeInTheDocument()
  })

  it("handles single page correctly", () => {
    render(
      <SimplePagination
        {...defaultProps}
        totalPages={1}
        totalCount={5}
        pageSize={10}
      />
    )

    expect(screen.getByText("Showing 1 to 5 of 5 items")).toBeInTheDocument()
    expect(screen.queryByLabelText("Go to first page")).not.toBeInTheDocument()
  })

  it("limits displayed page buttons according to maxPageButtons", () => {
    render(
      <SimplePagination
        {...defaultProps}
        totalPages={10}
        maxPageButtons={3}
        currentPage={5}
      />
    )

    expect(screen.getByText("5")).toBeInTheDocument()
    expect(screen.getByText("6")).toBeInTheDocument()
    expect(screen.getByText("7")).toBeInTheDocument()
    expect(screen.queryByText("1")).not.toBeInTheDocument()
    expect(screen.queryByText("10")).not.toBeInTheDocument()
  })

  it("calls onPageChange with correct page number", async () => {
    const user = userEvent.setup()
    const onPageChange = vi.fn()

    render(
      <SimplePagination
        {...defaultProps}
        currentPage={1}
        onPageChange={onPageChange}
      />
    )

    await user.click(screen.getByLabelText("Go to next page"))
    expect(onPageChange).toHaveBeenCalledWith(2)

    await user.click(screen.getByLabelText("Go to last page"))
    expect(onPageChange).toHaveBeenCalledWith(4)

    await user.click(screen.getByText("3"))
    expect(onPageChange).toHaveBeenCalledWith(2)
  })

  it("shows current page as active", () => {
    render(<SimplePagination {...defaultProps} currentPage={2} />)

    const currentPageButton = screen.getByText("3").closest("button")
    expect(currentPageButton).toHaveAttribute("data-active", "true")
  })

  describe("page size selector", () => {
    it("does not render page size selector when onPageSizeChange is not provided", () => {
      render(
        <SimplePagination {...defaultProps} pageSizeOptions={[10, 25, 50]} />
      )
      expect(screen.queryByRole("combobox")).not.toBeInTheDocument()
    })

    it("does not render page size selector when pageSizeOptions is not provided", () => {
      render(<SimplePagination {...defaultProps} onPageSizeChange={vi.fn()} />)
      expect(screen.queryByRole("combobox")).not.toBeInTheDocument()
    })

    it("does not render page size selector when pageSizeOptions is empty", () => {
      render(
        <SimplePagination
          {...defaultProps}
          onPageSizeChange={vi.fn()}
          pageSizeOptions={[]}
        />
      )
      expect(screen.queryByRole("combobox")).not.toBeInTheDocument()
    })

    it("renders page size selector when both props are provided", () => {
      render(
        <SimplePagination
          {...defaultProps}
          onPageSizeChange={vi.fn()}
          pageSizeOptions={[10, 25, 50, 100]}
        />
      )

      expect(screen.getByText(/per page:/i)).toBeInTheDocument()
      const select = screen.getByRole("combobox")
      expect(select).toBeInTheDocument()
    })

    it("uses itemLabel in page size label", () => {
      render(
        <SimplePagination
          {...defaultProps}
          itemLabel="projects"
          onPageSizeChange={vi.fn()}
          pageSizeOptions={[10, 25, 50, 100]}
        />
      )

      expect(screen.getByText(/Projects per page:/i)).toBeInTheDocument()
    })

    it("displays all page size options", () => {
      render(
        <SimplePagination
          {...defaultProps}
          onPageSizeChange={vi.fn()}
          pageSizeOptions={[10, 25, 50, 100]}
        />
      )

      const select = screen.getByRole("combobox")
      const options = select.querySelectorAll("option")

      expect(options).toHaveLength(4)
      expect(options[0]).toHaveValue("10")
      expect(options[1]).toHaveValue("25")
      expect(options[2]).toHaveValue("50")
      expect(options[3]).toHaveValue("100")
    })

    it("shows current page size as selected", () => {
      render(
        <SimplePagination
          {...defaultProps}
          pageSize={25}
          onPageSizeChange={vi.fn()}
          pageSizeOptions={[10, 25, 50, 100]}
        />
      )

      const select = screen.getByRole("combobox")
      expect(select).toHaveValue("25")
    })

    it("calls onPageSizeChange when a new page size is selected", async () => {
      const user = userEvent.setup()
      const onPageSizeChange = vi.fn()

      render(
        <SimplePagination
          {...defaultProps}
          onPageSizeChange={onPageSizeChange}
          pageSizeOptions={[10, 25, 50, 100]}
        />
      )

      const select = screen.getByRole("combobox")
      await user.selectOptions(select, "50")

      expect(onPageSizeChange).toHaveBeenCalledWith(50)
    })
  })
})
