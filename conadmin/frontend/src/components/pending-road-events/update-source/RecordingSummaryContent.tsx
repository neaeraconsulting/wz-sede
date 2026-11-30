import React from "react"
import { RecordingSummaryGetDto as RecordingSummary } from "@client-api/src"
import ContactInfo from "./ContactInfo"

interface RecordingSummaryContentProps {
  recordingSummary: RecordingSummary
}

const RecordingSummaryContent: React.FC<RecordingSummaryContentProps> = ({
  recordingSummary,
}) => {
  const contact = recordingSummary?.contactInfo || null

  if (!recordingSummary) return null

  return (
    <div className="grid grid-cols-1 gap-4 p-1 md:grid-cols-2">
      <div className="text-sm">
        <p className="text-xs italic">Details:</p>
        <p className="font-semibold">{recordingSummary.name}</p>
        <p className="border-divider-color mb-1 border-b pb-2">
          {recordingSummary.description || "No description available"}
        </p>
        {recordingSummary.lengthMeters ? (
          <p>Length: {recordingSummary.lengthMeters} meters</p>
        ) : null}
        {recordingSummary.positionAccuracyMeters ? (
          <p>
            Position Accuracy: {recordingSummary.positionAccuracyMeters} meters
          </p>
        ) : null}
      </div>
      {contact && <ContactInfo contact={contact} />}
    </div>
  )
}

export default RecordingSummaryContent
