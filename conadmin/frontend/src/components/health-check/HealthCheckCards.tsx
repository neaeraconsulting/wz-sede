import React from "react"
import { FaCheckCircle, FaTimesCircle } from "react-icons/fa"
import type { HealthInfo, ScheduledTasksData } from "../../hooks/useHealthCheck"

type Metrics = Record<string, number | null>

function formatBytes(bytes: number): string {
  if (bytes >= 1e9) return `${(bytes / 1e9).toFixed(1)} GB`
  if (bytes >= 1e6) return `${(bytes / 1e6).toFixed(1)} MB`
  return `${(bytes / 1e3).toFixed(0)} KB`
}

function formatPercent(value: number): string {
  return `${(value * 100).toFixed(1)}%`
}

function shortTaskName(target: string): string {
  const parts = target.split(".")
  const method = parts.pop() ?? target
  const cls = parts.pop() ?? ""
  return cls ? `${cls}.${method}` : method
}

function commitId(id: string | { full?: string; abbrev?: string }): string {
  return typeof id === "object" ? (id.abbrev ?? id.full ?? "") : id
}

export const StatusBadge = ({ status }: { status: string }) => {
  const up = status === "UP"
  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-full px-3 py-1 text-sm font-semibold ${
        up
          ? "bg-lightest-green text-dark-green dark:bg-dark-green dark:text-lightest-green"
          : "bg-light-red text-dark-red dark:bg-dark-red dark:text-light-red"
      }`}>
      {up ? <FaCheckCircle /> : <FaTimesCircle />}
      {status}
    </span>
  )
}

export const Card = ({
  title,
  children,
}: {
  title: string
  children: React.ReactNode
}) => (
  <div className="bg-page mb-4 break-inside-avoid rounded-lg p-4 shadow">
    <h3 className="text-muted-ink mb-3 text-xs font-semibold tracking-wider uppercase">
      {title}
    </h3>
    {children}
  </div>
)

const InfoRow = ({
  label,
  value,
}: {
  label: string
  value?: string | null
}) => {
  if (!value) return null
  return (
    <div className="border-divider-color flex items-start gap-2 border-b py-1.5 last:border-0">
      <span className="text-muted-ink w-36 shrink-0 text-sm">{label}</span>
      <span className="text-ink text-sm font-medium break-all">{value}</span>
    </div>
  )
}

const MetricRow = ({
  label,
  value,
  formatter = String,
}: {
  label: string
  value?: number | null
  formatter?: (value: number) => string
}) => {
  if (value === null || value === undefined) return null
  return <InfoRow label={label} value={formatter(value)} />
}

export const ScheduledTasksCard = ({
  tasks,
}: {
  tasks: ScheduledTasksData
}) => {
  const all = [
    ...(tasks.cron ?? []),
    ...(tasks.fixedDelay ?? []),
    ...(tasks.fixedRate ?? []),
    ...(tasks.custom ?? []),
  ]

  if (all.length === 0) return null

  return (
    <Card title="Scheduled Tasks">
      <div className="space-y-2">
        {all.map((task, i) => (
          <div key={i} className="even:bg-surface rounded px-3 py-2">
            <div className="text-ink text-sm font-medium">
              {shortTaskName(task.runnable.target)}
            </div>
            <div className="text-muted-ink mt-0.5 flex flex-wrap gap-x-4 text-xs">
              {task.expression && <span>cron: {task.expression}</span>}
              {task.nextExecution?.time && (
                <span>
                  next: {new Date(task.nextExecution.time).toLocaleString()}
                </span>
              )}
              {task.lastExecution?.time && (
                <span>
                  last: {new Date(task.lastExecution.time).toLocaleString()}
                  {task.lastExecution.status
                    ? ` (${task.lastExecution.status})`
                    : ""}
                </span>
              )}
            </div>
          </div>
        ))}
      </div>
    </Card>
  )
}

export const ApplicationInfoCard = ({ info }: { info: HealthInfo }) => (
  <Card title="Application Info">
    <InfoRow label="Version" value={info.build?.version} />
    {info.git?.commit?.id && (
      <InfoRow
        label="Build ID"
        value={`${commitId(info.git.commit.id)}${info.git.dirty === "true" ? " (dirty)" : ""}`}
      />
    )}
    <InfoRow
      label="Build Time"
      value={
        info.build?.time ? new Date(info.build.time).toLocaleString() : null
      }
    />
    <InfoRow
      label="Runtime Version"
      value={
        info.java?.runtime?.name || info.java?.runtime?.version
          ? `${info.java.runtime?.name ?? "Unknown runtime"} ${info.java.runtime?.version ?? ""}`.trim()
          : null
      }
    />
    <InfoRow
      label="Java Version"
      value={
        info.java?.version
          ? `${info.java.version} (${info.java?.vendor?.name ?? "unknown vendor"})`
          : null
      }
    />
  </Card>
)

export const RuntimeMetricsCard = ({ metrics }: { metrics: Metrics }) => {
  const hasAnyMetric = Object.values(metrics).some(
    (value) => value !== null && value !== undefined
  )

  if (!hasAnyMetric) return null

  return (
    <Card title="Runtime Metrics">
      <MetricRow
        label="Disk Free"
        value={metrics["disk.free"]}
        formatter={formatBytes}
      />
      <MetricRow
        label="Disk Total"
        value={metrics["disk.total"]}
        formatter={formatBytes}
      />
      <MetricRow
        label="Process CPU"
        value={metrics["process.cpu.usage"]}
        formatter={formatPercent}
      />
      <MetricRow
        label="System CPU"
        value={metrics["system.cpu.usage"]}
        formatter={formatPercent}
      />
      <MetricRow
        label="Live Threads"
        value={metrics["jvm.threads.live"]}
        formatter={(value) => value.toFixed(0)}
      />
      <MetricRow
        label="DB Active"
        value={metrics["hikaricp.connections.active"]}
        formatter={(value) => value.toFixed(0)}
      />
      <MetricRow
        label="DB Idle"
        value={metrics["hikaricp.connections.idle"]}
        formatter={(value) => value.toFixed(0)}
      />
      <MetricRow
        label="DB Max"
        value={metrics["hikaricp.connections.max"]}
        formatter={(value) => value.toFixed(0)}
      />
    </Card>
  )
}
