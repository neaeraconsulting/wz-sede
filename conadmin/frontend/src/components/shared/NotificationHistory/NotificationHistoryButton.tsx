import { lazy, Suspense, useState } from "react"
import type { ListNotificationHistoryRecordTypeEnum } from "@client-api"
import { Button } from "../Button"

const NotificationHistoryModal = lazy(
  () => import("./NotificationHistoryModal")
)

interface Props {
  recordId: string
  recordName: string
  recordType: ListNotificationHistoryRecordTypeEnum
}

export const NotificationHistoryButton = ({
  recordId,
  recordName,
  recordType,
}: Props) => {
  const [open, setOpen] = useState(false)

  return (
    <>
      <Button variant="outline" onClick={() => setOpen(true)}>
        Notification History
      </Button>
      {open && (
        <Suspense fallback={null}>
          <NotificationHistoryModal
            open={open}
            onOpenChange={setOpen}
            recordId={recordId}
            recordName={recordName}
            recordType={recordType}
          />
        </Suspense>
      )}
    </>
  )
}
