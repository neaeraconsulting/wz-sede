import React from "react"
import { enumToTitleCase } from "../../../utils/textFormatting"
import {
  RoadEventUpdateSourceGetDto as UpdateSource,
  FieldDeviceSummaryGetDto,
} from "@client-api/src"
import FieldDeviceSummaryContent from "./FieldDeviceSummaryContent"
import ReportSummaryContent from "./ReportSummaryContent"
import RecordingSummaryContent from "./RecordingSummaryContent"

interface UpdateSourceCardProps {
  updateSource: UpdateSource
}

const UpdateSourceCard: React.FC<UpdateSourceCardProps> = ({
  updateSource,
}) => {
  const summaryContent = () => {
    switch (updateSource.sourceType) {
      case "FIELD_DEVICE_SUMMARIES":
        return (
          updateSource.fieldDeviceSummaries && (
            <FieldDeviceSummaryContent
              deviceSummaries={updateSource.fieldDeviceSummaries}
            />
          )
        )
      case "REPORT_SUMMARY":
        return (
          updateSource.reportSummary && (
            <ReportSummaryContent reportSummary={updateSource.reportSummary} />
          )
        )
      case "RECORDING_SUMMARY":
        return (
          updateSource.recordingSummary && (
            <RecordingSummaryContent
              recordingSummary={updateSource.recordingSummary}
            />
          )
        )
      default:
        return null
    }
  }

  /**
   * Returns the most recent updateDate from an array of FieldDeviceSummaryGetDto
   * formatted as a locale-specific date-time string for display to end-users.
   * If there are no valid dates, returns null.
   */
  const getLatestFieldDeviceUpdateDateFormatted = (
    fieldDeviceSummaries?: FieldDeviceSummaryGetDto[]
  ): string | null => {
    if (!fieldDeviceSummaries || fieldDeviceSummaries.length === 0) return null

    const latestDate = fieldDeviceSummaries
      .map((s) => {
        // updateDate can be a Date, a string, or undefined; coerce to Date safely
        const d = s.updateDate ? s.updateDate : null
        return d && !isNaN(d.getTime()) ? d : null
      })
      .filter((d): d is Date => d !== null)
      .sort((a, b) => b.getTime() - a.getTime())[0]

    return latestDate ? latestDate.toLocaleString() : null
  }

  const extractTimestamp = (updateSource: UpdateSource) => {
    switch (updateSource.sourceType) {
      case "FIELD_DEVICE_SUMMARIES":
        return getLatestFieldDeviceUpdateDateFormatted(
          updateSource.fieldDeviceSummaries
        )
      case "REPORT_SUMMARY":
        return updateSource.reportSummary?.timestamp?.toLocaleString()
      case "RECORDING_SUMMARY":
        return updateSource.recordingSummary?.timestamp?.toLocaleString()
      default:
        return null
    }
  }

  return (
    <div className="prose dark:prose-invert max-w-none">
      <div className="bg-page mb-6 rounded-lg p-4">
        <div className="flex items-center justify-between">
          <h2>{enumToTitleCase(updateSource.sourceType)}</h2>
          <span className="text-sm">{extractTimestamp(updateSource)}</span>
        </div>
        {summaryContent()}
      </div>
    </div>
  )
}

export default UpdateSourceCard
