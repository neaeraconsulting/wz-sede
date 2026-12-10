import {
  BiChevronLeft,
  BiChevronRight,
  BiChevronsLeft,
  BiChevronsRight,
} from "react-icons/bi"
import { Button } from "./Button"
import { RxDividerVertical } from "react-icons/rx"
import { toSentenceCase } from "../../utils/textFormatting"

interface SimplePaginationProps {
  currentPage: number
  totalPages: number
  totalCount: number
  pageSize: number
  onPageChange: (page: number) => void
  onPageSizeChange?: (size: number) => void
  pageSizeOptions?: number[]
  maxPageButtons?: number
  itemLabel?: string
}

const SimplePagination = ({
  currentPage,
  totalPages,
  totalCount,
  pageSize,
  onPageChange,
  onPageSizeChange,
  pageSizeOptions,
  maxPageButtons = 5,
  itemLabel = "items",
}: SimplePaginationProps) => {
  const from = currentPage * pageSize + 1
  const to = Math.min((currentPage + 1) * pageSize, totalCount)

  const half = Math.floor(maxPageButtons / 2)
  let start = currentPage - half
  let end = currentPage + half

  if (start < 0) {
    start = 0
    end = Math.min(totalPages - 1, maxPageButtons - 1)
  }
  if (end >= totalPages) {
    end = totalPages - 1
    start = Math.max(0, totalPages - maxPageButtons)
  }
  const pages = Array.from({ length: end - start + 1 }, (_, i) => start + i)

  if (totalCount === 0) {
    return null
  }

  return (
    <nav aria-label="Pagination" className="w-full rounded p-2">
      <div className="flex items-center justify-between space-x-2">
        <div className="flex items-center">
          <span className="text-sm">
            {totalCount > 0
              ? `Showing ${from} to ${to} of ${totalCount} ${itemLabel}`
              : `No ${itemLabel} found`}
          </span>

          {onPageSizeChange &&
            pageSizeOptions &&
            pageSizeOptions.length > 0 && (
              <>
                <RxDividerVertical className="text-divider-color mx-1 my-auto text-lg" />
                <div className="flex items-center space-x-2">
                  <label
                    className="text-ink sentence-case text-sm"
                    htmlFor="simple-page-size">
                    {toSentenceCase(itemLabel)} per page:
                  </label>
                  <select
                    value={pageSize}
                    id="simple-page-size"
                    onChange={(e) => onPageSizeChange(Number(e.target.value))}
                    className="border-divider-color bg-surface text-ink rounded border p-1 text-sm">
                    {pageSizeOptions.map((size) => (
                      <option key={size} value={size}>
                        {size}
                      </option>
                    ))}
                  </select>
                </div>
              </>
            )}
        </div>

        {totalPages > 1 && (
          <div className="text-ink flex items-center space-x-1">
            <Button
              onClick={() => onPageChange(0)}
              disabled={currentPage === 0}
              aria-label="Go to first page">
              <BiChevronsLeft />
            </Button>

            <Button
              onClick={() => onPageChange(currentPage - 1)}
              disabled={currentPage === 0}
              aria-label="Go to previous page">
              <BiChevronLeft />
            </Button>

            <RxDividerVertical className="text-divider-color my-auto text-lg" />

            {pages.map((p) => (
              <Button
                key={p}
                onClick={() => onPageChange(p)}
                data-active={p === currentPage}
                className="rounded p-1 transition-colors duration-150 active:mx-2 active:scale-125 active:transform active:border-2 active:shadow-sm">
                <span className="sr-only">
                  {p === currentPage ? "Current page" : "Go to page "}
                </span>
                <span className="inline-block w-[3ch] text-center font-mono">
                  {p + 1}
                </span>
              </Button>
            ))}

            <RxDividerVertical className="text-divider-color my-auto text-lg" />

            <Button
              onClick={() => onPageChange(currentPage + 1)}
              disabled={currentPage >= totalPages - 1}
              aria-label="Go to next page">
              <BiChevronRight />
            </Button>

            <Button
              onClick={() => onPageChange(totalPages - 1)}
              disabled={currentPage >= totalPages - 1}
              aria-label="Go to last page">
              <BiChevronsRight />
            </Button>
          </div>
        )}
      </div>
    </nav>
  )
}

export default SimplePagination
