import React, { useState, useCallback, ReactNode } from "react"
import type { RoadSubEventPutDto as RoadSubEvent } from "@client-api"
import {
  RoadSubEventContext,
  RoadSubEventContextValue,
  RoadSubEventState,
  TrackedEvent,
} from "../context/RoadSubEventContext"

interface RoadSubEventProviderProps {
  children: ReactNode
  initialEvents?: RoadSubEvent[]
}

export const RoadSubEventProvider: React.FC<RoadSubEventProviderProps> = ({
  children,
  initialEvents = [],
}) => {
  const [state, setState] = useState<RoadSubEventState>(() => {
    const eventsMap = new Map<string | number, TrackedEvent>()
    initialEvents.forEach((event) => {
      if (event.id) {
        eventsMap.set(event.id, {
          event,
          isEdited: false,
        })
      }
    })
    return { events: eventsMap, deletedEvents: new Map() }
  })

  const addEvent = useCallback((eventData: Partial<RoadSubEvent>): string => {
    const tempId = `new-${Date.now()}-${Math.random().toString(36).substring(2, 11)}`
    const newEvent: RoadSubEvent = {
      milePostStart: eventData.milePostStart || 0,
      milePostEnd: eventData.milePostEnd || 0,
      ...eventData,
    } as RoadSubEvent

    setState((prev) => {
      const newMap = new Map(prev.events)
      newMap.set(tempId, {
        event: newEvent,
        isEdited: false,
        tempId,
      })
      return { ...prev, events: newMap }
    })

    return tempId
  }, [])

  const updateEvent = useCallback(
    (eventId: string | number, updates: Partial<RoadSubEvent>) => {
      setState((prev) => {
        const existingEntry = prev.events.get(eventId)
        if (!existingEntry) return prev

        const newMap = new Map(prev.events)
        newMap.set(eventId, {
          ...existingEntry,
          event: { ...existingEntry.event, ...updates },
          isEdited: !existingEntry.tempId,
        })
        return { ...prev, events: newMap }
      })
    },
    []
  )

  const deleteEvent = useCallback((eventId: string | number) => {
    setState((prev) => {
      const eventToDelete = prev.events.get(eventId)
      if (!eventToDelete) return prev

      const newEvents = new Map(prev.events)
      const newDeletedEvents = new Map(prev.deletedEvents)

      newEvents.delete(eventId)
      newDeletedEvents.set(eventId, eventToDelete)

      return { events: newEvents, deletedEvents: newDeletedEvents }
    })
  }, [])

  const undoDeleteEvent = useCallback((eventId: string | number) => {
    setState((prev) => {
      const eventToRestore = prev.deletedEvents.get(eventId)
      if (!eventToRestore) return prev

      const newEvents = new Map(prev.events)
      const newDeletedEvents = new Map(prev.deletedEvents)

      newDeletedEvents.delete(eventId)
      newEvents.set(eventId, eventToRestore)

      return { events: newEvents, deletedEvents: newDeletedEvents }
    })
  }, [])

  const getAllEvents = useCallback((): RoadSubEvent[] => {
    return Array.from(state.events.values()).map((tracked) => tracked.event)
  }, [state.events])

  const getFormState = useCallback((): RoadSubEvent[] => {
    return Array.from(state.events.values()).map((tracked) => {
      if (tracked.tempId) {
        // Remove id for new events
        const eventCopy = { ...tracked.event }
        delete (eventCopy as { id?: string | number }).id
        return eventCopy as RoadSubEvent
      }
      return tracked.event
    })
  }, [state.events])

  const clearEvents = useCallback(() => {
    setState({ events: new Map(), deletedEvents: new Map() })
  }, [])

  const setInitialEvents = useCallback((events: RoadSubEvent[]) => {
    const eventsMap = new Map<string | number, TrackedEvent>()
    events.forEach((event) => {
      if (event.id) {
        eventsMap.set(event.id, {
          event,
          isEdited: false,
        })
      }
    })
    setState({ events: eventsMap, deletedEvents: new Map() })
  }, [])

  const contextValue: RoadSubEventContextValue = {
    ...state,
    addEvent,
    updateEvent,
    deleteEvent,
    undoDeleteEvent,
    getAllEvents,
    getFormState,
    clearEvents,
    setInitialEvents,
  }

  return (
    <RoadSubEventContext.Provider value={contextValue}>
      {children}
    </RoadSubEventContext.Provider>
  )
}
