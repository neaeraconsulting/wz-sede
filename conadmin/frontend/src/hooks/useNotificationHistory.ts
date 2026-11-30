import { useCallback, useMemo } from "react"
import type { Pageable } from "@client-api"
import type {
  ListNotificationHistoryNotificationTypeEnum,
  ListNotificationHistoryRecordTypeEnum,
  ListNotificationHistoryTargetEnum,
} from "@client-api"
import { useDebounce } from "./useDebounce"
import { useRemoteData } from "./useRemoteData"
import { useApi } from "./useApi"

interface UseNotificationHistoryOptions {
  notificationType?: ListNotificationHistoryNotificationTypeEnum
  recordType?: ListNotificationHistoryRecordTypeEnum
  recordId?: string
  target?: ListNotificationHistoryTargetEnum
  page?: number
  size?: number
  debounceMs?: number
  enabled?: boolean
}

export function useNotificationHistory(
  options: UseNotificationHistoryOptions = {}
) {
  const { notificationHistoryApi } = useApi()

  const {
    notificationType,
    recordType,
    recordId,
    target,
    page = 0,
    size = 20,
    debounceMs = 300,
    enabled = true,
  } = options

  const [debouncedRecordId] = useDebounce(recordId?.trim() || "", debounceMs)

  const pageable = useMemo<Pageable>(
    () => ({ page, size, sort: ["createdAt,desc"] }),
    [page, size]
  )

  const fetcher = useCallback(
    async (signal: AbortSignal) => {
      const response = await notificationHistoryApi.listNotificationHistory(
        {
          pageable,
          notificationType,
          recordType,
          recordId: debouncedRecordId || undefined,
          target,
        },
        { signal }
      )

      return {
        records: response?.content ?? [],
        totalElements: response?.page?.totalElements ?? 0,
        totalPages: response?.page?.totalPages ?? 0,
        currentPage: response?.page?.number ?? 0,
        pageSize: response?.page?.size ?? size,
      }
    },
    [
      notificationHistoryApi,
      pageable,
      notificationType,
      recordType,
      debouncedRecordId,
      target,
      size,
    ]
  )

  const { data, loading, error, refetch } = useRemoteData(fetcher, { enabled })

  return {
    records: data?.records ?? [],
    totalElements: data?.totalElements ?? 0,
    totalPages: data?.totalPages ?? 0,
    currentPage: data?.currentPage ?? 0,
    pageSize: data?.pageSize ?? size,
    loading,
    error,
    refetch,
  }
}
