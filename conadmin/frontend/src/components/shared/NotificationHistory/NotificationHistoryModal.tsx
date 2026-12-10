import { useEffect, useRef, useState } from "react"
import * as Dialog from "@radix-ui/react-dialog"
import type { ListNotificationHistoryRecordTypeEnum } from "@client-api"
import { useNotificationHistory } from "../../../hooks/useNotificationHistory"
import { Button } from "../Button"
import Loader from "../Loader"
import SimplePagination from "../SimplePagination"
import { NotificationHistoryTableRow } from "./NotificationHistoryTableRow"

interface Props {
  open: boolean
  onOpenChange: (open: boolean) => void
  recordId: string
  recordName: string
  recordType: ListNotificationHistoryRecordTypeEnum
}

const NotificationHistoryModal = ({
  open,
  onOpenChange,
  recordId,
  recordName,
  recordType,
}: Props) => {
  const [page, setPage] = useState(0)
  const contentRef = useRef<HTMLDivElement>(null)

  const { records, loading, totalElements, totalPages, pageSize } =
    useNotificationHistory({
      recordId,
      recordType,
      page,
      size: 5,
      enabled: open,
    })

  // Preserve last known data to prevent layout shift during page transitions
  const [stableRecords, setStableRecords] = useState(records)
  const [stablePagination, setStablePagination] = useState({
    totalElements,
    totalPages,
    pageSize,
  })

  useEffect(() => {
    if (!loading) {
      setStableRecords(records)
      setStablePagination({ totalElements, totalPages, pageSize })
    }
  }, [loading, records, totalElements, totalPages, pageSize])

  const isInitialLoad = loading && stableRecords.length === 0
  const isPageTransition = loading && stableRecords.length > 0

  return (
    <Dialog.Root open={open} onOpenChange={onOpenChange}>
      <Dialog.Portal>
        <Dialog.Overlay className="fixed inset-0 z-50 bg-black/50" />
        <Dialog.Content
          ref={contentRef}
          className="bg-surface fixed top-1/2 left-1/2 z-50 flex max-h-[85vh] w-full max-w-3xl -translate-x-1/2 -translate-y-1/2 flex-col rounded-lg p-6 shadow-lg focus:outline-none">
          <div className="flex shrink-0 flex-col gap-2 pb-4">
            <Dialog.Title className="text-ink text-lg font-semibold">
              Notification History
            </Dialog.Title>
            <Dialog.Description asChild>
              <div className="text-muted-ink text-sm">
                Notification attempts for
                <span className="font-medium"> {recordName}</span>.
              </div>
            </Dialog.Description>
          </div>

          <div className="flex flex-col gap-4 overflow-y-auto">
            <div className="relative min-h-[12rem]">
              <Loader isLoading={isInitialLoad} />

              {isPageTransition && (
                <div className="absolute inset-0 z-10 flex items-center justify-center">
                  <Loader isLoading className="bg-surface/70 rounded-lg" />
                </div>
              )}

              {!isInitialLoad && stableRecords.length === 0 && (
                <p className="text-muted-ink py-8 text-center text-sm">
                  No notifications found.
                </p>
              )}

              {stableRecords.length > 0 && (
                <table
                  className={`text-ink w-full text-sm transition-opacity duration-150 ${isPageTransition ? "opacity-50" : ""}`}>
                  <thead>
                    <tr className="border-divider-color border-b text-left">
                      <th className="text-muted-ink pr-4 pb-2 font-medium whitespace-nowrap">
                        Date
                      </th>
                      <th className="text-muted-ink pr-4 pb-2 font-medium">
                        Type / Destination
                      </th>
                      <th className="text-muted-ink pr-4 pb-2 font-medium">
                        Target
                      </th>
                      <th className="text-muted-ink pb-2 font-medium">
                        Status
                      </th>
                    </tr>
                  </thead>
                  <tbody>
                    {stableRecords.map((r) => (
                      <NotificationHistoryTableRow
                        key={r.id}
                        record={r}
                        container={contentRef.current}
                      />
                    ))}
                  </tbody>
                </table>
              )}
            </div>
          </div>
          {stablePagination.totalPages > 1 && (
            <SimplePagination
              currentPage={page}
              totalPages={stablePagination.totalPages}
              totalCount={stablePagination.totalElements}
              pageSize={stablePagination.pageSize}
              onPageChange={setPage}
              itemLabel="notifications"
            />
          )}

          <div className="flex justify-end gap-2 pt-1">
            <Dialog.Close asChild>
              <Button variant="outline">Close</Button>
            </Dialog.Close>
          </div>
        </Dialog.Content>
      </Dialog.Portal>
    </Dialog.Root>
  )
}

export default NotificationHistoryModal
