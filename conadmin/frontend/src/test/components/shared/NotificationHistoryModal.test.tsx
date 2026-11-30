import { render, screen } from "@testing-library/react"
import { describe, it, expect, vi, beforeEach, Mock } from "vitest"
import userEvent from "@testing-library/user-event"
import {
  type NotificationHistoryGetDto as NotificationHistory,
  NotificationHistoryGetDtoNotificationTypeEnum as NotificationType,
  NotificationHistoryGetDtoRecordTypeEnum as NotificationRecordType,
  NotificationHistoryGetDtoTargetEnum as NotificationTarget,
} from "@client-api"

vi.mock("react-icons/md", () => ({
  MdOutlinePageview: () => <span data-testid="view-icon" />,
}))

vi.mock("../../../hooks/useNotificationHistory")

vi.mock("../../../components/shared/SimplePagination", () => ({
  default: ({
    currentPage,
    totalPages,
    onPageChange,
  }: {
    currentPage: number
    totalPages: number
    onPageChange: (p: number) => void
  }) => (
    <div data-testid="pagination">
      <span>
        Page {currentPage + 1} of {totalPages}
      </span>
      <button onClick={() => onPageChange(currentPage + 1)}>Next</button>
    </div>
  ),
}))

vi.mock("../../../components/shared/Loader", () => ({
  default: ({ isLoading }: { isLoading: boolean }) =>
    isLoading ? <div data-testid="loader" /> : null,
}))

import NotificationHistoryModal from "../../../components/shared/NotificationHistory/NotificationHistoryModal"
import { TruncatedCell } from "../../../components/shared/TruncatedCell"
import { NotificationHistoryTableRow } from "../../../components/shared/NotificationHistory/NotificationHistoryTableRow"
import { useNotificationHistory } from "../../../hooks/useNotificationHistory"

const mockUseNotificationHistory = useNotificationHistory as Mock

const defaultHookResult = {
  records: [],
  loading: false,
  totalElements: 0,
  totalPages: 0,
  pageSize: 5,
}

const makeRecord = (
  overrides: Partial<NotificationHistory> = {}
): NotificationHistory => ({
  id: 1,
  createdAt: new Date("2024-01-15T10:30:00"),
  notificationType: NotificationType.ProjectEndMilestone,
  destination: "test@example.com",
  target: NotificationTarget.Email,
  successful: true,
  errorMessage: undefined,
  recordId: "record-1",
  recordType: NotificationRecordType.Project,
  ...overrides,
})

const defaultModalProps = {
  open: true,
  onOpenChange: vi.fn(),
  recordId: "record-1",
  recordName: "Test Project",
  recordType: NotificationRecordType.Project,
}

// ─── TruncatedCell ────────────────────────────────────────────────────────────

describe("TruncatedCell", () => {
  it("renders short text inline without a button", () => {
    render(<TruncatedCell text="Short text" />)
    expect(screen.getByText("Short text")).toBeInTheDocument()
    expect(screen.queryByRole("button")).not.toBeInTheDocument()
  })

  it("applies className to the span for short text", () => {
    render(<TruncatedCell text="Short" className="text-xs" />)
    expect(screen.getByText("Short")).toHaveClass("text-xs")
  })

  it("renders a button with truncated text when text exceeds 48 chars", () => {
    const longText = "A".repeat(49)
    render(<TruncatedCell text={longText} />)
    const button = screen.getByRole("button")
    expect(button).toBeInTheDocument()
    expect(button.textContent).toContain("A".repeat(48) + "…")
  })

  it("shows full text in popover when trigger is clicked", async () => {
    const user = userEvent.setup()
    const longText =
      "This is a very long text that exceeds the truncation limit of forty-eight characters"
    render(<TruncatedCell text={longText} />)

    await user.click(screen.getByRole("button"))

    expect(screen.getByText(longText)).toBeInTheDocument()
  })

  it("shows label in popover when provided", async () => {
    const user = userEvent.setup()
    const longText = "A".repeat(80)
    render(<TruncatedCell text={longText} label="Error Message" />)

    await user.click(screen.getByRole("button"))

    expect(screen.getByText("Error Message")).toBeInTheDocument()
  })

  it("does not show label in popover when not provided", async () => {
    const user = userEvent.setup()
    const longText = "A".repeat(80)
    render(<TruncatedCell text={longText} />)

    await user.click(screen.getByRole("button"))

    expect(screen.queryByText("Error Message")).not.toBeInTheDocument()
  })

  it("respects a custom truncateLength", () => {
    render(<TruncatedCell text="Hello World" truncateLength={5} />)
    expect(screen.getByRole("button")).toBeInTheDocument()
    expect(screen.queryByText("Hello World")).not.toBeInTheDocument()
  })

  it("renders inline when text length equals truncateLength", () => {
    render(<TruncatedCell text="Hello" truncateLength={5} />)
    expect(screen.queryByRole("button")).not.toBeInTheDocument()
    expect(screen.getByText("Hello")).toBeInTheDocument()
  })
})

// ─── NotificationHistoryTableRow ─────────────────────────────────────────────

describe("NotificationHistoryTableRow", () => {
  const renderRow = (record: NotificationHistory) =>
    render(
      <table>
        <tbody>
          <NotificationHistoryTableRow record={record} container={null} />
        </tbody>
      </table>
    )

  it("renders the notification type in title case", () => {
    renderRow(
      makeRecord({ notificationType: NotificationType.ProjectEndMilestone })
    )
    expect(screen.getByText("Project End Milestone")).toBeInTheDocument()
  })

  it("renders the target value", () => {
    renderRow(makeRecord({ target: NotificationTarget.Email }))
    expect(screen.getByText(NotificationTarget.Email)).toBeInTheDocument()
  })

  it("shows 'Sent' pill for successful notifications", () => {
    renderRow(makeRecord({ successful: true }))
    expect(screen.getByText("Sent")).toBeInTheDocument()
  })

  it("shows 'Failed' pill for unsuccessful notifications", () => {
    renderRow(makeRecord({ successful: false }))
    expect(screen.getByText("Failed")).toBeInTheDocument()
  })

  it("renders destination when provided", () => {
    renderRow(makeRecord({ destination: "user@example.com" }))
    expect(screen.getByText("user@example.com")).toBeInTheDocument()
  })

  it("does not render destination when absent", () => {
    renderRow(makeRecord({ destination: undefined }))
    expect(screen.queryByText("user@example.com")).not.toBeInTheDocument()
  })

  it("renders error message when present", () => {
    renderRow(makeRecord({ successful: false, errorMessage: "Timeout error" }))
    expect(screen.getByText("Timeout error")).toBeInTheDocument()
  })

  it("does not render error area when errorMessage is absent", () => {
    renderRow(makeRecord({ errorMessage: undefined }))
    expect(screen.queryByText("Error Message")).not.toBeInTheDocument()
  })

  it("truncates a long destination with a button", () => {
    const longDest =
      "a-very-long-email-address@some-extremely-long-domain.example.com"
    renderRow(makeRecord({ destination: longDest }))
    expect(screen.getByTitle("Click to view full text")).toBeInTheDocument()
  })

  it("truncates a long error message with a button", () => {
    const longError =
      "This is a very long error message that definitely exceeds the truncation character limit"
    renderRow(makeRecord({ successful: false, errorMessage: longError }))
    const buttons = screen.getAllByRole("button")
    expect(buttons.length).toBeGreaterThan(0)
  })
})

// ─── NotificationHistoryModal ─────────────────────────────────────────────────

describe("NotificationHistoryModal", () => {
  beforeEach(() => {
    mockUseNotificationHistory.mockReturnValue(defaultHookResult)
  })

  describe("visibility", () => {
    it("renders dialog when open", () => {
      render(<NotificationHistoryModal {...defaultModalProps} />)
      expect(screen.getByRole("dialog")).toBeInTheDocument()
    })

    it("does not render dialog when closed", () => {
      render(<NotificationHistoryModal {...defaultModalProps} open={false} />)
      expect(screen.queryByRole("dialog")).not.toBeInTheDocument()
    })
  })

  describe("header", () => {
    it("renders title", () => {
      render(<NotificationHistoryModal {...defaultModalProps} />)
      expect(screen.getByText("Notification History")).toBeInTheDocument()
    })

    it("renders the record name in the description", () => {
      render(
        <NotificationHistoryModal
          {...defaultModalProps}
          recordName="My Project"
        />
      )
      expect(screen.getByText("My Project")).toBeInTheDocument()
    })
  })

  describe("loading state", () => {
    it("shows loader on initial load (no records yet)", () => {
      mockUseNotificationHistory.mockReturnValue({
        ...defaultHookResult,
        loading: true,
        records: [],
      })
      render(<NotificationHistoryModal {...defaultModalProps} />)
      expect(screen.getByTestId("loader")).toBeInTheDocument()
    })

    it("does not show initial loader when records exist during page transition", () => {
      mockUseNotificationHistory.mockReturnValue({
        ...defaultHookResult,
        loading: true,
        records: [makeRecord()],
      })
      render(<NotificationHistoryModal {...defaultModalProps} />)
      // The table should still be visible (no full-page loader)
      expect(screen.getByRole("table")).toBeInTheDocument()
    })
  })

  describe("empty state", () => {
    it("shows empty message when not loading and no records", () => {
      mockUseNotificationHistory.mockReturnValue({
        ...defaultHookResult,
        loading: false,
        records: [],
      })
      render(<NotificationHistoryModal {...defaultModalProps} />)
      expect(screen.getByText("No notifications found.")).toBeInTheDocument()
    })

    it("does not show empty message while loading", () => {
      mockUseNotificationHistory.mockReturnValue({
        ...defaultHookResult,
        loading: true,
        records: [],
      })
      render(<NotificationHistoryModal {...defaultModalProps} />)
      expect(
        screen.queryByText("No notifications found.")
      ).not.toBeInTheDocument()
    })
  })

  describe("records table", () => {
    it("renders table with column headers when records exist", () => {
      mockUseNotificationHistory.mockReturnValue({
        ...defaultHookResult,
        records: [makeRecord()],
      })
      render(<NotificationHistoryModal {...defaultModalProps} />)
      expect(screen.getByRole("table")).toBeInTheDocument()
      expect(screen.getByText("Date")).toBeInTheDocument()
      expect(screen.getByText("Type / Destination")).toBeInTheDocument()
      expect(screen.getByText("Target")).toBeInTheDocument()
      expect(screen.getByText("Status")).toBeInTheDocument()
    })

    it("renders a row for each record", () => {
      mockUseNotificationHistory.mockReturnValue({
        ...defaultHookResult,
        records: [
          makeRecord({
            id: 1,
            notificationType: NotificationType.ProjectEndMilestone,
          }),
          makeRecord({
            id: 2,
            notificationType: NotificationType.NewPendingRoadEvent,
          }),
        ],
      })
      render(<NotificationHistoryModal {...defaultModalProps} />)
      expect(screen.getByText("Project End Milestone")).toBeInTheDocument()
      expect(screen.getByText("New Pending Road Event")).toBeInTheDocument()
    })

    it("does not render table when there are no records", () => {
      render(<NotificationHistoryModal {...defaultModalProps} />)
      expect(screen.queryByRole("table")).not.toBeInTheDocument()
    })
  })

  describe("pagination", () => {
    it("shows pagination when totalPages > 1", () => {
      mockUseNotificationHistory.mockReturnValue({
        ...defaultHookResult,
        records: [makeRecord()],
        totalPages: 3,
        totalElements: 15,
      })
      render(<NotificationHistoryModal {...defaultModalProps} />)
      expect(screen.getByTestId("pagination")).toBeInTheDocument()
    })

    it("hides pagination when totalPages <= 1", () => {
      mockUseNotificationHistory.mockReturnValue({
        ...defaultHookResult,
        records: [makeRecord()],
        totalPages: 1,
        totalElements: 3,
      })
      render(<NotificationHistoryModal {...defaultModalProps} />)
      expect(screen.queryByTestId("pagination")).not.toBeInTheDocument()
    })

    it("passes page change through to the hook on next page click", async () => {
      const user = userEvent.setup()
      mockUseNotificationHistory.mockReturnValue({
        ...defaultHookResult,
        records: [makeRecord()],
        totalPages: 3,
        totalElements: 15,
      })
      render(<NotificationHistoryModal {...defaultModalProps} />)
      await user.click(screen.getByText("Next"))
      expect(mockUseNotificationHistory).toHaveBeenCalledWith(
        expect.objectContaining({ page: 1 })
      )
    })
  })

  describe("close button", () => {
    it("renders the close button", () => {
      render(<NotificationHistoryModal {...defaultModalProps} />)
      expect(screen.getByRole("button", { name: "Close" })).toBeInTheDocument()
    })

    it("calls onOpenChange(false) when close button is clicked", async () => {
      const user = userEvent.setup()
      const onOpenChange = vi.fn()
      render(
        <NotificationHistoryModal
          {...defaultModalProps}
          onOpenChange={onOpenChange}
        />
      )
      await user.click(screen.getByRole("button", { name: "Close" }))
      expect(onOpenChange).toHaveBeenCalledWith(false)
    })
  })

  describe("hook integration", () => {
    it("passes recordId, recordType, and enabled to the hook", () => {
      render(<NotificationHistoryModal {...defaultModalProps} />)
      expect(mockUseNotificationHistory).toHaveBeenCalledWith(
        expect.objectContaining({
          recordId: "record-1",
          recordType: NotificationRecordType.Project,
          enabled: true,
          size: 5,
        })
      )
    })

    it("passes enabled=false to the hook when modal is closed", () => {
      render(<NotificationHistoryModal {...defaultModalProps} open={false} />)
      expect(mockUseNotificationHistory).toHaveBeenCalledWith(
        expect.objectContaining({ enabled: false })
      )
    })
  })
})
