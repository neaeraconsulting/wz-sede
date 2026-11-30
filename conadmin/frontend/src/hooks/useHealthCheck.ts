import { useCallback, useEffect, useState } from "react"

interface ComponentHealth {
  status: string
  details?: Record<string, unknown>
}

interface HealthStatus {
  status: "UP" | "DOWN" | "OUT_OF_SERVICE" | "UNKNOWN"
  components?: Record<string, ComponentHealth>
}

export interface HealthInfo {
  java?: {
    version?: string
    vendor?: { name?: string }
    runtime?: { name?: string; version?: string }
  }
  git?: {
    dirty?: string
    commit?: {
      id?: string | { full?: string; abbrev?: string }
    }
  }
  build?: {
    version?: string
    time?: string
  }
}

interface MetricValue {
  measurements: Array<{ statistic: string; value: number }>
}

interface ActuatorLinks {
  _links?: Record<string, { href: string; templated?: boolean }>
}

interface MetricsList {
  names?: string[]
}

interface ScheduledTask {
  runnable: { target: string }
  expression?: string
  nextExecution?: { time: string }
  lastExecution?: { time: string; status?: string }
}

export interface ScheduledTasksData {
  cron?: ScheduledTask[]
  fixedDelay?: ScheduledTask[]
  fixedRate?: ScheduledTask[]
  custom?: ScheduledTask[]
}

const usefulMetricNames = [
  "process.uptime",
  "disk.free",
  "disk.total",
  "process.cpu.usage",
  "system.cpu.usage",
  "jvm.threads.live",
  "hikaricp.connections.active",
  "hikaricp.connections.idle",
  "hikaricp.connections.max",
]

const getBasePath = () =>
  import.meta.env.DEV ? "" : (import.meta.env.VITE_API_URL ?? "")

async function fetchJson<T>(
  url: string,
  additionalSuccessStatuses: readonly number[] = []
): Promise<T | null> {
  const res = await window.fetch(url)
  return res.ok || additionalSuccessStatuses.includes(res.status)
    ? ((await res.json()) as T)
    : null
}

async function fetchMetric(base: string, name: string): Promise<number | null> {
  try {
    const data = await fetchJson<MetricValue>(
      `${base}/actuator/metrics/${name}`
    )
    return (
      data?.measurements.find((m) => m.statistic === "VALUE")?.value ?? null
    )
  } catch {
    return null
  }
}

export const useHealthCheck = () => {
  const [health, setHealth] = useState<HealthStatus | null>(null)
  const [info, setInfo] = useState<HealthInfo | null>(null)
  const [metrics, setMetrics] = useState<Record<string, number | null>>({})
  const [scheduledTasks, setScheduledTasks] =
    useState<ScheduledTasksData | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [lastCheckTime, setLastCheckTime] = useState<Date | null>(null)

  const load = useCallback(async () => {
    setLoading(true)
    setError(null)
    const base = getBasePath()
    try {
      const rootData = await fetchJson<ActuatorLinks>(`${base}/actuator`)
      if (!rootData) throw new Error("Actuator unreachable")

      const links = rootData._links ?? {}
      const hasLink = (name: string) => Boolean(links[name]?.href)

      const [healthData, infoData, tasksData, metricsList] = await Promise.all([
        fetchJson<HealthStatus>(`${base}/actuator/health`, [503]),
        hasLink("info") ? fetchJson<HealthInfo>(`${base}/actuator/info`) : null,
        hasLink("scheduledtasks")
          ? fetchJson<ScheduledTasksData>(`${base}/actuator/scheduledtasks`)
          : null,
        hasLink("metrics")
          ? fetchJson<MetricsList>(`${base}/actuator/metrics`)
          : null,
      ])

      if (!healthData) throw new Error("Actuator health unreachable")

      const availableMetrics = metricsList?.names ?? []
      const metricsToFetch = usefulMetricNames.filter((name) =>
        availableMetrics.includes(name)
      )

      const metricEntries = await Promise.all(
        metricsToFetch.map(async (name) => [
          name,
          await fetchMetric(base, name),
        ])
      )

      setHealth(healthData)
      setInfo(infoData)
      setScheduledTasks(tasksData)
      setMetrics(Object.fromEntries(metricEntries))
    } catch (e) {
      setError(e as Error)
    } finally {
      setLastCheckTime(new Date())
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    load()
  }, [load])

  return {
    health,
    info,
    metrics,
    scheduledTasks,
    loading,
    error,
    refresh: load,
    lastCheckTime,
  }
}
