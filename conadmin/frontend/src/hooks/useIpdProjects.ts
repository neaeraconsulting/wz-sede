import { useState, useEffect, useCallback } from "react"
import type { ListIpdProjectsRequest, IpdProjectDbo as Ipd } from "@client-api"
import { useApi } from "./useApi"

export interface UseIpdParams {
  pageIndex: number
  pageSize: number
  sorting: string[]
  filter: string
}

interface UseIpdResult {
  data: Ipd[]
  totalPages: number
  totalCount: number
  loading: boolean
  error: Error | null
}

export function useIpdProjects({
  pageIndex,
  pageSize,
  sorting,
  filter,
}: UseIpdParams): UseIpdResult {
  const { ipdProjectApi } = useApi()
  const [data, setData] = useState<Ipd[]>([])
  const [totalPages, setTotalPages] = useState(0)
  const [totalCount, setTotalCount] = useState(0)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<Error | null>(null)

  const fetchProjects = useCallback(async () => {
    setLoading(true)
    setError(null)

    try {
      const params: ListIpdProjectsRequest = {
        pageable: {
          page: pageIndex,
          size: pageSize,
          sort: sorting,
        },
        name: filter,
      }

      const res = await ipdProjectApi.listIpdProjects(params)

      if (
        res.page?.totalPages !== undefined &&
        pageIndex >= res.page?.totalPages
      ) {
        setTotalPages(res.page?.totalPages)
        setData([])
        setTotalCount(res.page?.totalElements ?? 0)
      } else {
        setData(res.content ?? [])
        setTotalPages(res.page?.totalPages ?? 0)
        setTotalCount(res.page?.totalElements ?? 0)
      }
    } catch (err) {
      setData([])
      setTotalPages(0)
      setTotalCount(0)
      setError(err as Error)
    } finally {
      setLoading(false)
    }
  }, [ipdProjectApi, pageIndex, pageSize, sorting, filter])

  useEffect(() => {
    let isActive = true

    ;(async () => {
      if (!isActive) return
      await fetchProjects()
    })()

    return () => {
      isActive = false
    }
  }, [fetchProjects])

  return { data, totalPages, totalCount, loading, error }
}
