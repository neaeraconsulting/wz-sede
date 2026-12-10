import React, { useEffect, ReactNode } from "react"
import { useMapState } from "../../../context/MapContext"

interface MapLayerContainerProps {
  children?: ReactNode
}

export const MapLayerContainer: React.FC<MapLayerContainerProps> = ({
  children,
}) => {
  const { isReady, context } = useMapState()

  useEffect(() => {
    if (
      !isReady ||
      !context?.mainMap?.map ||
      !context?.view ||
      !context?.zoomToAll
    )
      return
    const { zoomToAll } = context

    zoomToAll()
  }, [isReady, context])

  return <>{children}</>
}

export default MapLayerContainer
