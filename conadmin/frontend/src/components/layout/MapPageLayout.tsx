import React, { ReactNode } from "react"
import ErrorBoundary from "../shared/ErrorBoundary"

interface MapPageLayoutProps {
  sidebar: ReactNode
  mapContent: ReactNode
}

export const MapPageLayout: React.FC<MapPageLayoutProps> = ({
  sidebar,
  mapContent,
}) => {
  return (
    <div className="flex flex-1 overflow-hidden ps-2">
      <aside className="w-1/2">{sidebar}</aside>
      <main className="flex-1">
        <ErrorBoundary>{mapContent}</ErrorBoundary>
      </main>
    </div>
  )
}

export default MapPageLayout
