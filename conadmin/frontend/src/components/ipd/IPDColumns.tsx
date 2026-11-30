import { ColumnDef } from "@tanstack/react-table"
import type { IpdProjectDbo as Ipd } from "@client-api"
import { RxDividerVertical } from "react-icons/rx"

const formatDate = (dateString: string) => {
  const date = new Date(dateString)
  return date.toLocaleDateString()
}

const formatCurrency = (amount: number) => {
  return amount ? `$${amount.toLocaleString()}` : "-"
}

export const ipdColumns: ColumnDef<Ipd>[] = [
  { accessorKey: "contractorName", header: "Contractor" },
  {
    accessorKey: "reName",
    header: "Resident Engineer",
    cell: ({ row }) => {
      const { reName, reLead, reCity, rePhone } = row.original

      return (
        <div className="">
          <div className="flex flex-wrap justify-between align-middle font-semibold">
            {reName}
            {reLead && (
              <span
                className={`inline-flex items-center gap-2 rounded-md px-2 py-1 text-xs font-medium capitalize ring-1 ring-inset ${
                  reLead.toLowerCase() === "yes"
                    ? "bg-green-50 text-green-700 ring-green-600/10 dark:bg-green-900 dark:text-green-200 dark:ring-green-600/20"
                    : "bg-red-50 text-red-700 ring-red-600/10 dark:bg-red-900 dark:text-red-200 dark:ring-red-600/20"
                }`}>
                Lead: {reLead.toLowerCase()}
              </span>
            )}
          </div>
          <div className="flex flex-wrap text-sm text-gray-600 dark:text-gray-300">
            {rePhone && <span>{rePhone}</span>}
            {reCity && (
              <>
                <RxDividerVertical className="text-divider-color my-auto text-lg" />
                <span>{reCity}</span>
              </>
            )}
          </div>
        </div>
      )
    },
  },
  { accessorKey: "projectName", header: "Project" },

  {
    accessorKey: "estComplDat",
    header: "Est. Compl. Date",
    cell: ({ getValue }) => formatDate(getValue<string>()),
  },
  {
    accessorKey: "origCntrctAmt",
    header: "Orig. Amt",
    cell: ({ getValue }) => formatCurrency(getValue<number>()),
  },
  {
    accessorKey: "totCntrctAmt",
    header: "Total Amt",
    cell: ({ getValue }) => formatCurrency(getValue<number>()),
  },
  {
    accessorKey: "engEstAmt",
    header: "Est. Cost",
    cell: ({ getValue }) => formatCurrency(getValue<number>()),
  },
]
