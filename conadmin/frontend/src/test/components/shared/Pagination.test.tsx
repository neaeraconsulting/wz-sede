// Pagination.test.tsx
import React from "react"
import { render, screen, fireEvent } from "@testing-library/react"
import {
  useReactTable,
  getCoreRowModel,
  ColumnDef,
  Table,
} from "@tanstack/react-table"
import { describe, it, expect } from "vitest"
import Pagination from "../../../components/shared/Pagination"

type Row = { id: number }

// A little wrapper that wires up a real TanStack Table instance:
const PaginationHarness = ({
  totalCount,
  initialPageIndex = 0,
  initialPageSize = 5,
}: {
  totalCount: number
  initialPageIndex?: number
  initialPageSize?: number
}) => {
  const data = Array.from({ length: totalCount }, (_, i) => ({ id: i + 1 }))
  const columns: ColumnDef<Row>[] = [{ accessorKey: "id", header: "ID" }]

  const [pagination, setPagination] = React.useState({
    pageIndex: initialPageIndex,
    pageSize: initialPageSize,
  })

  const table = useReactTable({
    data,
    columns,
    state: { pagination },
    manualPagination: true,
    pageCount: Math.ceil(totalCount / pagination.pageSize),
    getCoreRowModel: getCoreRowModel(),
    onPaginationChange: setPagination,
  })

  return <Pagination table={table as Table<Row>} totalCount={totalCount} />
}

describe("Pagination", () => {
  it("disables all nav on a single-page set", () => {
    render(<PaginationHarness totalCount={3} initialPageSize={5} />)
    expect(screen.getByText("Showing 1 to 3 of 3")).toBeInTheDocument()
    expect(screen.getByRole("button", { name: /first page/i })).toBeDisabled()
    expect(
      screen.getByRole("button", { name: /previous page/i })
    ).toBeDisabled()
    expect(screen.getByRole("button", { name: /next page/i })).toBeDisabled()
    expect(screen.getByRole("button", { name: /last page/i })).toBeDisabled()
  })

  it("navigates forward and back across multiple pages", () => {
    render(<PaginationHarness totalCount={12} initialPageSize={5} />)

    expect(screen.getByText("Showing 1 to 5 of 12")).toBeInTheDocument()
    fireEvent.click(screen.getByRole("button", { name: /next page/i }))

    expect(screen.getByText("Showing 6 to 10 of 12")).toBeInTheDocument()
    fireEvent.click(screen.getByRole("button", { name: /last page/i }))

    expect(screen.getByText("Showing 11 to 12 of 12")).toBeInTheDocument()
    fireEvent.click(screen.getByRole("button", { name: /first page/i }))

    expect(screen.getByText("Showing 1 to 5 of 12")).toBeInTheDocument()
  })

  it("handles manual page-input changes, capping at 1…N and falling back on NaN", () => {
    render(<PaginationHarness totalCount={30} initialPageSize={10} />)

    const input = screen.getByRole("spinbutton", { name: /Go to page input/i })

    fireEvent.change(input, { target: { value: "2" } })
    expect(screen.getByText("Showing 11 to 20 of 30")).toBeInTheDocument()

    fireEvent.change(input, { target: { value: "0" } })
    expect(screen.getByText("Showing 1 to 10 of 30")).toBeInTheDocument()

    fireEvent.change(input, { target: { value: "5" } })
    expect(screen.getByText("Showing 21 to 30 of 30")).toBeInTheDocument()

    fireEvent.change(input, { target: { value: "abc" } })
    expect(screen.getByText("Showing 1 to 10 of 30")).toBeInTheDocument()
  })

  it("shows `No results found` when totalCount is 0", () => {
    render(<PaginationHarness totalCount={0} />)

    expect(screen.getByText("No results found")).toBeInTheDocument()

    expect(screen.queryByLabelText(/Rows per page/i)).toBeNull()
    expect(screen.queryByRole("button", { name: /next page/i })).toBeNull()
  })
})
