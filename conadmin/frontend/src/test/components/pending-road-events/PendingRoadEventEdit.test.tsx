/* eslint-disable react/prop-types */
import { screen } from "@testing-library/react"
import userEvent from "@testing-library/user-event"
import { describe, it, expect, vi } from "vitest"
import PendingRoadEventEdit from "../../../components/pending-road-events/PendingRoadEventEdit"
import { renderWithProviders } from "../../test-utils"
import {
  makeRoadEvent,
  makeFakeRoadEventUpdateSource,
  makeRoadEventFormData,
  makeRoadSubEventFormData,
} from "../../fixtures"
import { SubEventDecision } from "../../../utils/road-sub-event/types"
import { PendingRoadSubEventsListProps } from "../../../components/pending-road-events/road-sub-events/PendingRoadSubEventsList"
import { PendingRoadEventFormProps } from "../../../components/pending-road-events/form/PendingRoadEventForm"

vi.mock("../../../hooks/gis/useRouteCandidates", () => ({
  fetchCommonRouteNamesByRoute: vi.fn().mockResolvedValue({}),
}))

// Mock child components
vi.mock(
  "../../../components/pending-road-events/update-source/UpdateSourceCard",
  () => ({
    default: () => <span data-testid="update-source-card-mock" />,
  })
)

vi.mock(
  "../../../components/pending-road-events/road-sub-events/PendingRoadSubEventsList",
  () => {
    const MockPendingRoadSubEventsList: React.FC<
      PendingRoadSubEventsListProps
    > = ({ subEvents, onDecision, onAddNew }) => {
      // Use the first subEvent as the target of the buttons
      const key =
        subEvents?.[0]?.id != null ? String(subEvents[0].id) : "index-0"

      return (
        <div data-testid="pending-sub-events-list-mock">
          <button onClick={() => onDecision(key, SubEventDecision.Accepted)}>
            approve
          </button>
          <button onClick={() => onDecision(key, SubEventDecision.Rejected)}>
            reject
          </button>
          <button onClick={() => onDecision(key, SubEventDecision.None)}>
            reset
          </button>
          <button
            onClick={() => {
              // Approve all sub-events
              subEvents.forEach((subEvent, index) => {
                const subEventKey = subEvent.id
                  ? String(subEvent.id)
                  : `index-${index}`
                onDecision(subEventKey, SubEventDecision.Accepted)
              })
            }}>
            approve-all
          </button>
          {onAddNew && (
            <button onClick={() => onAddNew()}>add-sub-event</button>
          )}
        </div>
      )
    }

    return {
      PendingRoadSubEventsList: MockPendingRoadSubEventsList,
    }
  }
)

vi.mock(
  "../../../components/pending-road-events/form/PendingRoadEventForm",
  () => {
    const MockPendingRoadEventForm = ({
      pendingRoadEvent: initialValues,
      onSubmit,
      isSubmitting,
      validateSubEvents,
    }: PendingRoadEventFormProps) => {
      return (
        <div data-testid="pending-road-event-form-mock">
          <button
            disabled={isSubmitting}
            onClick={() => {
              if (validateSubEvents) {
                const validationResult = validateSubEvents()
                if (validationResult !== true) {
                  return // Don't submit if validation fails
                }
              }
              onSubmit(initialValues!)
            }}>
            submit-form
          </button>
        </div>
      )
    }

    return {
      PendingRoadEventForm: MockPendingRoadEventForm,
    }
  }
)

describe("PendingRoadEventEdit", () => {
  it("displays page title and NEW pill for new road events", () => {
    const pendingRoadEvent = makeRoadEventFormData({ id: 1 })
    const updateSource = makeFakeRoadEventUpdateSource()

    renderWithProviders(
      <PendingRoadEventEdit
        pendingRoadEvent={pendingRoadEvent}
        updateSource={updateSource}
      />
    )

    expect(screen.getByText("Reviewing New Road Event")).toBeInTheDocument()
    expect(screen.getByText("New")).toBeInTheDocument()
  })

  it("displays page title and CHANGE pill when existing road event is provided", () => {
    const pendingRoadEvent = makeRoadEventFormData({ id: 1 })
    const existingRoadEvent = makeRoadEvent({ id: 2, name: "Existing Event" })
    const updateSource = makeFakeRoadEventUpdateSource()

    renderWithProviders(
      <PendingRoadEventEdit
        pendingRoadEvent={pendingRoadEvent}
        existingRoadEvent={existingRoadEvent}
        updateSource={updateSource}
      />
    )

    expect(screen.getByText("Reviewing Updated Road Event")).toBeInTheDocument()
    expect(screen.getByText("Change")).toBeInTheDocument()
  })

  it("renders form when road event data is provided", () => {
    const pendingRoadEvent = makeRoadEventFormData({ id: 1 })
    const updateSource = makeFakeRoadEventUpdateSource()

    renderWithProviders(
      <PendingRoadEventEdit
        pendingRoadEvent={pendingRoadEvent}
        updateSource={updateSource}
      />
    )

    expect(
      screen.getByTestId("pending-road-event-form-mock")
    ).toBeInTheDocument()
  })

  it("renders UpdateSourceCard when road event is provided", () => {
    const pendingRoadEvent = makeRoadEventFormData({ id: 1 })
    const updateSource = makeFakeRoadEventUpdateSource()

    renderWithProviders(
      <PendingRoadEventEdit
        pendingRoadEvent={pendingRoadEvent}
        updateSource={updateSource}
      />
    )

    expect(screen.getByTestId("update-source-card-mock")).toBeInTheDocument()
  })

  it("renders PendingRoadSubEventsList when road event has sub-events", () => {
    const pendingRoadEvent = makeRoadEventFormData({
      id: 1,
      roadSubEvents: [
        makeRoadSubEventFormData({ id: 1 }),
        makeRoadSubEventFormData({ id: 2 }),
      ],
    })
    const updateSource = makeFakeRoadEventUpdateSource()

    renderWithProviders(
      <PendingRoadEventEdit
        pendingRoadEvent={pendingRoadEvent}
        updateSource={updateSource}
      />
    )

    expect(
      screen.getByTestId("pending-sub-events-list-mock")
    ).toBeInTheDocument()
  })

  it("does not render PendingRoadSubEventsList when road event has no sub-events", () => {
    const pendingRoadEvent = makeRoadEventFormData({
      id: 1,
      roadSubEvents: [],
    })
    const updateSource = makeFakeRoadEventUpdateSource()

    renderWithProviders(
      <PendingRoadEventEdit
        pendingRoadEvent={pendingRoadEvent}
        updateSource={updateSource}
      />
    )

    expect(
      screen.queryByTestId("pending-sub-events-list-mock")
    ).not.toBeInTheDocument()
  })

  // Form submission tests
  describe("form submission", () => {
    it("approves a road event with accepted sub-events", async () => {
      const pendingRoadEvent = makeRoadEventFormData({
        id: 1,
        roadSubEvents: [
          makeRoadSubEventFormData({ id: 1 }),
          makeRoadSubEventFormData({ id: 2 }),
        ],
      })
      const updateSource = makeFakeRoadEventUpdateSource()
      const approvePendingRoadEvent = vi
        .fn()
        .mockResolvedValue({ success: true })

      renderWithProviders(
        <PendingRoadEventEdit
          pendingRoadEvent={pendingRoadEvent}
          updateSource={updateSource}
        />,
        {
          pendingRoadEventsCtx: {
            approvePendingRoadEvent,
            reload: vi.fn(),
          },
        }
      )

      const user = userEvent.setup()
      await screen.findByTestId("pending-sub-events-list-mock")
      await user.click(screen.getByText("approve-all"))
      await user.click(screen.getByText("submit-form"))

      expect(approvePendingRoadEvent).toHaveBeenCalledWith(
        updateSource.requestId,
        expect.objectContaining({
          roadSubEvents: [
            expect.objectContaining({ id: 1 }),
            expect.objectContaining({ id: 2 }),
          ],
        })
      )
    })

    it("excludes rejected sub-events from the submission payload", async () => {
      const pendingRoadEvent = makeRoadEventFormData({
        id: 1,
        roadSubEvents: [
          makeRoadSubEventFormData({ id: 1 }),
          makeRoadSubEventFormData({ id: 2 }),
        ],
      })
      const updateSource = makeFakeRoadEventUpdateSource()
      const approvePendingRoadEvent = vi
        .fn()
        .mockResolvedValue({ success: true })

      renderWithProviders(
        <PendingRoadEventEdit
          pendingRoadEvent={pendingRoadEvent}
          updateSource={updateSource}
        />,
        {
          pendingRoadEventsCtx: {
            approvePendingRoadEvent,
            reload: vi.fn(),
          },
        }
      )

      const user = userEvent.setup()
      await screen.findByTestId("pending-sub-events-list-mock")
      // First approve all sub-events
      await user.click(screen.getByText("approve-all"))
      // Then reject the first sub-event (overwriting its approval)
      await user.click(screen.getByText("reject"))
      await user.click(screen.getByText("submit-form"))

      expect(approvePendingRoadEvent).toHaveBeenCalledWith(
        updateSource.requestId,
        expect.objectContaining({
          roadSubEvents: [expect.objectContaining({ id: 2 })],
        })
      )

      const lastCall =
        approvePendingRoadEvent.mock.calls[
          approvePendingRoadEvent.mock.calls.length - 1
        ]
      expect(lastCall).toBeDefined()
      const [, submissionPayload] = lastCall!
      expect(submissionPayload.roadSubEvents).toHaveLength(1)
    })

    it("displays validation error when submitting without approving all sub-events", async () => {
      const pendingRoadEvent = makeRoadEventFormData({
        id: 1,
        roadSubEvents: [
          makeRoadSubEventFormData({ id: 1 }),
          makeRoadSubEventFormData({ id: 2 }),
        ],
      })
      const updateSource = makeFakeRoadEventUpdateSource()
      const approvePendingRoadEvent = vi
        .fn()
        .mockResolvedValue({ success: true })

      renderWithProviders(
        <PendingRoadEventEdit
          pendingRoadEvent={pendingRoadEvent}
          updateSource={updateSource}
        />,
        {
          pendingRoadEventsCtx: {
            approvePendingRoadEvent,
            reload: vi.fn(),
          },
        }
      )

      const user = userEvent.setup()
      await screen.findByTestId("pending-sub-events-list-mock")

      // Try to submit without approving any sub-events
      await user.click(screen.getByText("submit-form"))

      // Should display validation error
      expect(
        screen.getByText(
          /Please review all 2 road sub events and mark each as accepted or rejected \(0\/2 reviewed\)/
        )
      ).toBeInTheDocument()

      // Should not have called approval function
      expect(approvePendingRoadEvent).not.toHaveBeenCalled()
    })

    it("displays validation error when only some sub-events are approved", async () => {
      const pendingRoadEvent = makeRoadEventFormData({
        id: 1,
        roadSubEvents: [
          makeRoadSubEventFormData({ id: 1 }),
          makeRoadSubEventFormData({ id: 2 }),
          makeRoadSubEventFormData({ id: 3 }),
        ],
      })
      const updateSource = makeFakeRoadEventUpdateSource()
      const approvePendingRoadEvent = vi
        .fn()
        .mockResolvedValue({ success: true })

      renderWithProviders(
        <PendingRoadEventEdit
          pendingRoadEvent={pendingRoadEvent}
          updateSource={updateSource}
        />,
        {
          pendingRoadEventsCtx: {
            approvePendingRoadEvent,
            reload: vi.fn(),
          },
        }
      )

      const user = userEvent.setup()
      await screen.findByTestId("pending-sub-events-list-mock")

      // Approve only one sub-event
      await user.click(screen.getByText("approve"))

      // Try to submit
      await user.click(screen.getByText("submit-form"))

      // Should display validation error showing 1/3 reviewed
      expect(
        screen.getByText(
          /Please review all 3 road sub events and mark each as accepted or rejected \(1\/3 reviewed\)/
        )
      ).toBeInTheDocument()

      // Should not have called approval function
      expect(approvePendingRoadEvent).not.toHaveBeenCalled()
    })

    it("displays error alert when form submission fails", async () => {
      const pendingRoadEvent = makeRoadEventFormData({
        id: 1,
        roadSubEvents: [makeRoadSubEventFormData({ id: 1 })],
      })
      const updateSource = makeFakeRoadEventUpdateSource()
      const approvePendingRoadEvent = vi
        .fn()
        .mockResolvedValue({ success: false, error: "Network error occurred" })

      renderWithProviders(
        <PendingRoadEventEdit
          pendingRoadEvent={pendingRoadEvent}
          updateSource={updateSource}
        />,
        {
          pendingRoadEventsCtx: {
            approvePendingRoadEvent,
            reload: vi.fn(),
          },
        }
      )

      const user = userEvent.setup()
      await screen.findByTestId("pending-sub-events-list-mock")

      // Approve the sub-event
      await user.click(screen.getByText("approve"))

      // Submit the form
      await user.click(screen.getByText("submit-form"))

      // Should display error message (details are collapsed by default)
      expect(
        await screen.findByText("Failed to approve road event")
      ).toBeInTheDocument()

      // Should have called the approval function
      expect(approvePendingRoadEvent).toHaveBeenCalledTimes(1)
    })

    it("displays generic error message when submission fails without error details", async () => {
      const pendingRoadEvent = makeRoadEventFormData({
        id: 1,
        roadSubEvents: [makeRoadSubEventFormData({ id: 1 })],
      })
      const updateSource = makeFakeRoadEventUpdateSource()
      const approvePendingRoadEvent = vi
        .fn()
        .mockResolvedValue({ success: false })

      renderWithProviders(
        <PendingRoadEventEdit
          pendingRoadEvent={pendingRoadEvent}
          updateSource={updateSource}
        />,
        {
          pendingRoadEventsCtx: {
            approvePendingRoadEvent,
            reload: vi.fn(),
          },
        }
      )

      const user = userEvent.setup()
      await screen.findByTestId("pending-sub-events-list-mock")

      // Approve the sub-event
      await user.click(screen.getByText("approve"))

      // Submit the form
      await user.click(screen.getByText("submit-form"))
      expect(
        await screen.findByText("Failed to approve road event")
      ).toBeInTheDocument()

      // Should have called the approval function
      expect(approvePendingRoadEvent).toHaveBeenCalledTimes(1)
    })
  })
})
