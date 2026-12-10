import React from "react"
import { MdOutlineRefresh } from "react-icons/md"
import { FaExclamationTriangle } from "react-icons/fa"
import { useHealthCheck } from "../../hooks/useHealthCheck"
import Loader from "../shared/Loader"
import StateMessage from "../shared/StateMessage"
import { Button } from "../shared/Button"
import {
  ApplicationInfoCard,
  Card,
  RuntimeMetricsCard,
  ScheduledTasksCard,
  StatusBadge,
} from "./HealthCheckCards"

function formatUptime(seconds: number): string {
  const d = Math.floor(seconds / 86400)
  const h = Math.floor((seconds % 86400) / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  const s = Math.floor(seconds % 60)
  if (d > 0) return `${d}d ${h}h ${m}m`
  if (h > 0) return `${h}h ${m}m ${s}s`
  if (m > 0) return `${m}m ${s}s`
  return `${s}s`
}

const HealthCheck: React.FC = () => {
  const {
    health,
    info,
    metrics,
    scheduledTasks,
    loading,
    error,
    refresh,
    lastCheckTime,
  } = useHealthCheck()
  const uptime = metrics["process.uptime"]

  return (
    <div className="page w-full">
      <div className="p-4">
        <div className="flex items-center justify-between">
          <h1>Health Check</h1>
          <div>
            {lastCheckTime && (
              <span className="text-muted-ink mr-4 text-sm">
                Last checked: {lastCheckTime.toLocaleTimeString()}
              </span>
            )}
            <Button
              onClick={refresh}
              size="md"
              variant="primary"
              disabled={loading}
              className="group">
              <MdOutlineRefresh
                className={`text-base ${loading ? "animate-spin" : "transition-transform duration-300 group-hover:rotate-180"}`}
              />
              Refresh
            </Button>
          </div>
        </div>
      </div>

      <div className="flex-1 overflow-auto px-4 pb-6">
        {loading && !health && (
          <div className="flex items-center justify-center py-20">
            <Loader isLoading={loading} />
          </div>
        )}

        {error && (
          <StateMessage
            variant="error"
            icon={FaExclamationTriangle}
            title="Unreachable"
            message={error.message}
            className="py-20">
            <Button onClick={refresh} size="lg" className="group mt-5">
              <MdOutlineRefresh className="text-xl" />
              Retry
            </Button>
          </StateMessage>
        )}

        {health && (
          <div className="lg:columns-2 lg:gap-4">
            <Card title="Overall Status">
              <div className="flex items-center gap-3">
                <StatusBadge status={health.status} />
                <span className="text-muted-ink text-sm">
                  {health.status === "UP"
                    ? "All systems operational"
                    : "One or more systems are down"}
                </span>
                {uptime !== null && uptime !== undefined && (
                  <span className="text-muted-ink ml-auto text-sm">
                    Up {formatUptime(uptime)}
                  </span>
                )}
              </div>
            </Card>

            {health.components && (
              <Card title="Components">
                <div className="space-y-1">
                  {Object.entries(health.components).map(
                    ([name, component]) => (
                      <div
                        key={name}
                        className="even:bg-surface flex items-center justify-between rounded px-3 py-2">
                        <span className="text-ink text-sm font-medium capitalize">
                          {name === "db"
                            ? "Database"
                            : name.replace(/([A-Z])/g, " $1").trim()}
                        </span>
                        <StatusBadge status={component.status} />
                      </div>
                    )
                  )}
                </div>
              </Card>
            )}

            {scheduledTasks && <ScheduledTasksCard tasks={scheduledTasks} />}
            {info && <ApplicationInfoCard info={info} />}
            <RuntimeMetricsCard metrics={metrics} />
          </div>
        )}
      </div>
    </div>
  )
}

export default HealthCheck
