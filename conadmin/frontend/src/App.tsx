import { useEffect, useState } from "react"
import AppHeader from "./components/shared/AppHeader"
import ReadOnlyBanner from "./components/shared/ReadOnlyBanner"

import { ThemeProvider } from "./providers/ThemeProvider"
import {
  HashRouter,
  Navigate,
  Route,
  Routes,
  useLocation,
} from "react-router-dom"
import ProjectsPage from "./components/pages/ProjectsPage"
import IPDPage from "./components/pages/IPDPage"
import FieldDevicePage from "./components/pages/FieldDevicesPage"
import RoadEventsPage from "./components/pages/RoadEventsPage"
import { GlobalMapProvider } from "./providers/GlobalMapProvider"
import PendingRoadEventsPage from "./components/pages/PendingRoadEventsPage"
import HealthCheckPage from "./components/pages/HealthCheckPage"
import FeedPage from "./components/pages/FeedPage"

const AppContent = () => {
  const location = useLocation()
  const mapRoutes = [
    "/projects",
    "/road-events",
    "/field-devices",
    "/pending-road-events",
    "/feeds",
  ]
  const isMapPage = mapRoutes.some((route) =>
    location.pathname.startsWith(route)
  )

  if (isMapPage) {
    return (
      <GlobalMapProvider>
        <Routes>
          <Route path="projects/*" element={<ProjectsPage />} />
          <Route path="road-events/*" element={<RoadEventsPage />} />
          <Route path="field-devices/*" element={<FieldDevicePage />} />
          <Route
            path="pending-road-events/*"
            element={<PendingRoadEventsPage />}
          />
          <Route path="feeds/*" element={<FeedPage />} />
          <Route path="*" element={<Navigate to="/projects" replace />} />
        </Routes>
      </GlobalMapProvider>
    )
  }

  return (
    <Routes>
      <Route path="ipds/*" element={<IPDPage />} />
      <Route path="health/*" element={<HealthCheckPage />} />
      <Route path="*" element={<Navigate to="/projects" replace />} />
    </Routes>
  )
}

const App = () => {
  const [isReadOnly, setIsReadOnly] = useState(false)

  useEffect(() => {
    const basePath = import.meta.env.DEV
      ? ""
      : (import.meta.env.VITE_API_URL ?? "")
    fetch(`${basePath}/api/admin/mode`)
      .then((res) => res.json())
      .then((data: { readOnly?: boolean }) =>
        setIsReadOnly(data.readOnly ?? false)
      )
      .catch(() => {})
  }, [])

  return (
    <ThemeProvider>
      <HashRouter>
        <div className="bg-surface text-ink flex h-screen flex-col overflow-hidden">
          {isReadOnly && <ReadOnlyBanner />}
          <AppHeader />
          <AppContent />
        </div>
      </HashRouter>
    </ThemeProvider>
  )
}

export default App
