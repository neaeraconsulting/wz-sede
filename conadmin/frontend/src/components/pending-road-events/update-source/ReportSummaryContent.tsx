import React from "react"
import { ReportSummaryGetDto as ReportSummary } from "@client-api/src"
import ContactInfo from "./ContactInfo"

interface ReportSummaryContentProps {
  reportSummary: ReportSummary
}

const ReportSummaryContent: React.FC<ReportSummaryContentProps> = ({
  reportSummary,
}) => {
  const contact = reportSummary?.contactInfo || null
  return (
    <div className="grid grid-cols-1 gap-4 p-1 text-sm md:grid-cols-2">
      <div>
        <p className="text-xs italic">Details:</p>
        <p className="font-semibold">{reportSummary.name}</p>
        <p>{reportSummary.description}</p>
      </div>
      {contact && <ContactInfo contact={contact} />}
    </div>
  )
}

export default ReportSummaryContent
