import { Table } from "@tanstack/react-table"
import {
  BiChevronLeft,
  BiChevronRight,
  BiChevronsLeft,
  BiChevronsRight,
} from "react-icons/bi"
import { Button } from "./Button"
import { RxDividerVertical } from "react-icons/rx"

interface PaginationProps<T> {
  table: Table<T>
  totalCount: number
  pageSizeOptions?: number[]
  maxPageButtons?: number
}

const Pagination = <T,>({
  table,
  totalCount,
  pageSizeOptions = [10, 20, 50, 100],
  maxPageButtons = 5,
}: PaginationProps<T>) => {
  const { pageIndex, pageSize } = table.getState().pagination
  const totalPages = table.getPageCount()

  const from = pageIndex * pageSize + 1
  const to = Math.min((pageIndex + 1) * pageSize, totalCount)

  const half = Math.floor(maxPageButtons / 2)
  let start = pageIndex - half
  let end = pageIndex + half
  if (start < 0) {
    start = 0
    end = Math.min(totalPages - 1, maxPageButtons - 1)
  }
  if (end > totalPages - 1) {
    end = totalPages - 1
    start = Math.max(0, totalPages - maxPageButtons)
  }
  const pages = Array.from({ length: end - start + 1 }, (_, i) => start + i)

  return (
    <nav aria-label="Pagination" className="w-full p-2">
      <div className="flex items-center justify-between space-x-2">
        <div className="text-ink">
          {totalCount > 0
            ? `Showing ${from} to ${to} of ${totalCount}`
            : "No results found"}
        </div>
        {totalCount > 0 && (
          <div className="flex items-center space-x-2">
            <label className="text-ink" htmlFor="page-size">
              Rows per page:
            </label>
            <select
              value={pageSize}
              id="page-size"
              onChange={(e) => table.setPageSize(Number(e.target.value))}
              className="border-divider-color bg-surface text-ink rounded border p-1 text-sm">
              {pageSizeOptions.map((size) => (
                <option key={size} value={size}>
                  {size}
                </option>
              ))}
            </select>
          </div>
        )}
        {totalCount > 0 && (
          <div className="flex items-center space-x-1">
            <Button
              onClick={() => table.setPageIndex(0)}
              disabled={pageIndex === 0}
              aria-label="Go to first page"
              className="bg-surface">
              <BiChevronsLeft />
            </Button>

            <Button
              onClick={() => table.previousPage()}
              disabled={!table.getCanPreviousPage()}
              aria-label="Go to previous page"
              className="bg-surface">
              <BiChevronLeft />
            </Button>

            <RxDividerVertical className="text-divider-color my-auto text-lg" />

            {pages.map((p) => (
              <Button
                key={p}
                onClick={() => table.setPageIndex(p)}
                data-active={p === pageIndex}
                className="active:border-primary/50 bg-surface rounded p-1 transition-colors duration-150 active:mx-2 active:scale-125 active:transform active:border-2 active:shadow-sm">
                <span className="sr-only">
                  {p === pageIndex ? "Current page" : "Go to page "}
                </span>
                <span className="inline-block w-[3ch] text-center font-mono">
                  {p + 1}
                </span>
              </Button>
            ))}

            <RxDividerVertical className="text-divider-color my-auto text-lg" />

            <Button
              onClick={() => table.nextPage()}
              disabled={!table.getCanNextPage()}
              aria-label="Go to next page"
              className="bg-surface">
              <BiChevronRight />
            </Button>

            <Button
              onClick={() => table.setPageIndex(totalPages - 1)}
              disabled={pageIndex === totalPages - 1}
              aria-label="Go to last page"
              className="bg-surface">
              <BiChevronsRight />
            </Button>

            <label
              htmlFor="page-input"
              className="text-ink ms-5 me-1"
              aria-label="Go to page input">
              Go to page:
            </label>
            <input
              id="page-input"
              type="number"
              min={1}
              max={totalPages}
              value={pageIndex + 1}
              onChange={(e) => {
                let page = Number(e.target.value) - 1
                if (isNaN(page)) page = 0
                page = Math.min(Math.max(page, 0), totalPages - 1)
                table.setPageIndex(page)
              }}
              className="border-divider-color bg-surface text-ink rounded border p-1 text-center text-sm"
            />
          </div>
        )}
      </div>
    </nav>
  )
}

export default Pagination
