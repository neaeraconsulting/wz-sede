import React, { useMemo, useState } from "react"
import {
  PaginationState,
  SortingState,
  flexRender,
  getCoreRowModel,
  useReactTable,
} from "@tanstack/react-table"
import { FaExclamationTriangle, FaSearch } from "react-icons/fa"
import Loader from "../shared/Loader"
import StateMessage from "../shared/StateMessage"
import { Button } from "../shared/Button"
import { CiEraser } from "react-icons/ci"
import { FaSort, FaSortDown, FaSortUp } from "react-icons/fa6"
import { ipdColumns } from "./IPDColumns"
import { useDebounce } from "../../hooks/useDebounce"
import { useIpdProjects } from "../../hooks/useIpdProjects"
import { MdOutlineRefresh } from "react-icons/md"
import Pagination from "../shared/Pagination"
import SearchBox from "../shared/SearchBox"

type SearchOpts = {
  filter: string
  pageIndex: number
  pageSize: number
  sorting: SortingState
}

const IPDList: React.FC = () => {
  const [opts, setOpts] = useState<SearchOpts>({
    filter: "",
    pageIndex: 0,
    pageSize: 10,
    sorting: [],
  })

  const [debounced, isDebouncing] = useDebounce(opts, 300)

  const sortParams = useMemo(
    () => debounced.sorting.map((s) => `${s.id},${s.desc ? "desc" : "asc"}`),
    [debounced.sorting]
  )

  const { data, totalPages, totalCount, loading, error } = useIpdProjects({
    pageIndex: debounced.pageIndex,
    pageSize: debounced.pageSize,
    sorting: sortParams,
    filter: debounced.filter,
  })

  const isLoading = loading || isDebouncing

  const table = useReactTable({
    data,
    columns: ipdColumns,
    pageCount: totalPages,
    state: {
      pagination: {
        pageIndex: opts.pageIndex,
        pageSize: opts.pageSize,
      },
      sorting: opts.sorting,
      globalFilter: opts.filter,
    },
    manualPagination: true,
    manualSorting: true,
    manualFiltering: true,
    onPaginationChange: (updater) =>
      setOpts((old) => {
        let next: PaginationState
        if (typeof updater === "function") {
          next = updater({
            pageIndex: old.pageIndex,
            pageSize: old.pageSize,
          })
        } else next = updater
        return {
          ...old,
          pageIndex: next.pageIndex,
          pageSize: next.pageSize,
        }
      }),
    onSortingChange: (f) =>
      setOpts((old) => {
        let next: SortingState
        if (typeof f === "function") {
          next = f(old.sorting)
        } else next = f

        return { ...old, sorting: next }
      }),
    onGlobalFilterChange: (f) =>
      setOpts((o) => ({ ...o, filter: f, pageIndex: 0 })),
    getCoreRowModel: getCoreRowModel(),
  })

  const { getHeaderGroups, getRowModel } = table

  return (
    <div className="page w-full">
      <div className="p-4">
        <div className="mb-2 flex items-center justify-between">
          <h1>IPD Construction Projects</h1>
        </div>
        <SearchBox
          value={opts.filter}
          onChange={(value) => table.setGlobalFilter(value)}
          placeholder="Search Ipd Projects..."
        />
      </div>
      <div className="flex-1 overflow-auto px-4">
        <div className="rounded shadow-lg">
          <table
            className="bg-surface mb-15 w-full border-separate border-spacing-0 rounded"
            aria-busy={isLoading}>
            <thead className="sticky top-0 z-10 bg-gray-400 dark:bg-gray-700">
              <tr className="text-ink text-sm font-semibold">
                {getHeaderGroups().map((hg) =>
                  hg.headers.map((header) => {
                    const sortDir = header.column.getIsSorted()
                    const Icon =
                      sortDir === "asc"
                        ? FaSortUp
                        : sortDir === "desc"
                          ? FaSortDown
                          : FaSort
                    return (
                      <th
                        key={header.id}
                        onClick={header.column.getToggleSortingHandler()}
                        className="cursor-pointer px-3 py-2 text-start select-none first:rounded-tl last:rounded-tr">
                        <div className="inline-flex items-center gap-1">
                          {flexRender(
                            header.column.columnDef.header,
                            header.getContext()
                          )}
                          <Icon />
                        </div>
                      </th>
                    )
                  })
                )}
              </tr>
            </thead>
            <tbody className="relative">
              {getRowModel().rows.map((row) => (
                <tr key={row.id} className="odd:bg-surface even:bg-page">
                  {row.getVisibleCells().map((cell) => (
                    <td key={cell.id} className="px-3 py-2">
                      {flexRender(
                        cell.column.columnDef.cell,
                        cell.getContext()
                      )}
                    </td>
                  ))}
                </tr>
              ))}
              {isLoading && !error && (
                <tr>
                  <td colSpan={ipdColumns.length}>
                    <div className="bg-surface/40 absolute inset-0 z-10 flex items-center justify-center p-1 backdrop-blur-xs duration-150">
                      <div className="relative z-20">
                        <Loader isLoading={isLoading}></Loader>
                      </div>
                    </div>
                  </td>
                </tr>
              )}
              <tr>
                {error && (
                  <td colSpan={ipdColumns.length} className="p-8">
                    <StateMessage
                      variant="error"
                      icon={FaExclamationTriangle}
                      title="Error"
                      message={error.message}>
                      <Button
                        onClick={() => window.location.reload()}
                        size="lg"
                        className="group mt-5">
                        <MdOutlineRefresh className="rotate-180 transform text-xl transition-transform duration-400 ease-in-out group-hover:rotate-360" />
                        Refresh
                      </Button>
                    </StateMessage>
                  </td>
                )}
                {getRowModel().rows.length === 0 && !error && (
                  <td colSpan={ipdColumns.length} className="p-8">
                    <StateMessage
                      variant="empty"
                      icon={FaSearch}
                      title="Nothing to see here!"
                      className="my-5"
                      message={
                        opts.filter
                          ? "No results — try a different search or reset below."
                          : "No IPD projects available."
                      }>
                      {opts.filter && (
                        <Button
                          onClick={() => table.setGlobalFilter("")}
                          size="lg"
                          variant="primary"
                          className="mt-5">
                          <CiEraser className="text-xl" /> Reset Search
                        </Button>
                      )}
                    </StateMessage>
                  </td>
                )}
              </tr>
            </tbody>
          </table>
        </div>
      </div>
      <div className="sticky bottom-0 z-20">
        <span className="bg-page border-divider-color inline-flex w-full items-center gap-2 rounded-t-lg border-t p-2 px-4">
          <Pagination table={table} totalCount={totalCount} />
        </span>
      </div>
    </div>
  )
}

export default IPDList
