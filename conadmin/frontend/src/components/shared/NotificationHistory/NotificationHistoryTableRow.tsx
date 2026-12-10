import type { NotificationHistoryGetDto } from "@client-api"
import { Pill } from "../Pill"
import { TruncatedCell } from "../TruncatedCell"
import { enumToTitleCase } from "../../../utils/textFormatting"

export const NotificationHistoryTableRow = ({
  record,
  container,
}: {
  record: NotificationHistoryGetDto
  container: HTMLElement | null
}) => (
  <tr className="border-divider-color border-b last:border-0">
    <td className="py-2 pr-4 align-top whitespace-nowrap">
      {record.createdAt ? record.createdAt.toLocaleString() : "-"}
    </td>
    <td className="py-2 pr-4 align-top">
      <div>{enumToTitleCase(record.notificationType ?? "")}</div>
      {record.destination && (
        <div className="mt-0.5">
          <TruncatedCell
            text={record.destination}
            className="text-muted-ink text-xs"
            container={container}
          />
        </div>
      )}
    </td>
    <td className="py-2 pr-4 align-top">{record.target}</td>
    <td className="py-2 align-top">
      <div className="flex flex-col items-start gap-1">
        <Pill variant={record.successful ? "success" : "danger"}>
          {record.successful ? "Sent" : "Failed"}
        </Pill>
        {record.errorMessage && (
          <TruncatedCell
            text={record.errorMessage}
            className="text-muted-ink text-xs"
            container={container}
            label="Error Message"
          />
        )}
      </div>
    </td>
  </tr>
)
