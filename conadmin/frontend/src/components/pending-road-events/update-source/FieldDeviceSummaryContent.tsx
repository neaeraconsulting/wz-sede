import React from "react"
import { FieldDeviceSummaryGetDto as FieldDeviceSummary } from "@client-api/src"

interface FieldDeviceSummaryContentProps {
  deviceSummaries: FieldDeviceSummary[]
}

const FieldDeviceSummaryContent: React.FC<FieldDeviceSummaryContentProps> = ({
  deviceSummaries,
}) => {
  return (
    <div className="p-1">
      <p className="text-xs italic">
        {deviceSummaries.length} Field Device
        {deviceSummaries.length !== 1 ? "s" : ""}:
      </p>
      <div className="mt-2 flex gap-2 overflow-x-auto">
        {deviceSummaries.map((deviceSummary, idx) => (
          <div key={idx} className="bg-surface flex-shrink-0 rounded p-2">
            <p className="text-sm font-semibold">
              {deviceSummary.fieldDeviceId}
            </p>
            {deviceSummary.updateDate && (
              <p className="text-xs text-gray-600 dark:text-gray-400">
                Updated: {deviceSummary.updateDate.toLocaleString()}
              </p>
            )}
          </div>
        ))}
      </div>
    </div>
  )
}

export default FieldDeviceSummaryContent
