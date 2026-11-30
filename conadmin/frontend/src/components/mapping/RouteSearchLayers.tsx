import React, { useEffect, useRef } from "react"
import GraphicsLayer from "@arcgis/core/layers/GraphicsLayer"
import Graphic from "@arcgis/core/Graphic"
import { useMapState } from "../../context/MapContext"
import { getRouteSearchSymbol } from "../../utils/mapping/Symbols"
import { RouteCandidate } from "../../utils/geometry/types"

interface RouteSearchLayersProps {
  candidates: RouteCandidate[]
  selectedRouteId: string | null
  hoveredRouteId: string | null
  onRouteClick?: (candidate: RouteCandidate) => void
}

const RouteSearchLayers: React.FC<RouteSearchLayersProps> = ({
  candidates,
  selectedRouteId,
  hoveredRouteId,
  onRouteClick,
}) => {
  const { isReady, context, zoomToAll } = useMapState()
  const layerRef = useRef<GraphicsLayer | null>(null)

  // Create/cleanup layer
  useEffect(() => {
    if (!isReady || !context?.mainMap?.map) return

    const layer = new GraphicsLayer({ title: "Route Search Results" })
    context.mainMap.map.add(layer)
    layerRef.current = layer

    return () => {
      if (layerRef.current && context?.mainMap?.map) {
        context.mainMap.map.remove(layerRef.current)
        layerRef.current = null
      }
    }
  }, [isReady, context])

  // Update graphics when candidates, selection, or hover changes
  useEffect(() => {
    const layer = layerRef.current
    if (!layer) return

    // Clear existing graphics
    layer.removeAll()

    if (candidates.length === 0) return

    // Build graphics from candidates
    const graphics: Graphic[] = []

    if (selectedRouteId != null) {
      // Only show the selected candidate
      const selected = candidates.find((c) => c.routeId === selectedRouteId)
      if (selected) {
        graphics.push(
          new Graphic({
            geometry: selected.geometry,
            symbol: getRouteSearchSymbol("selected"),
            attributes: {
              id: selected.id,
              routeId: selected.routeId,
            },
          })
        )
      }
    } else {
      let hoveredCandidate: RouteCandidate | null = null

      for (const candidate of candidates) {
        if (candidate.routeId === hoveredRouteId) {
          hoveredCandidate = candidate
          continue
        }
        graphics.push(
          new Graphic({
            geometry: candidate.geometry,
            symbol: getRouteSearchSymbol("base"),
            attributes: {
              id: candidate.id,
              routeId: candidate.routeId,
            },
          })
        )
      }

      // Add hovered candidate last so it renders on top
      if (hoveredCandidate) {
        graphics.push(
          new Graphic({
            geometry: hoveredCandidate.geometry,
            symbol: getRouteSearchSymbol("hovered"),
            attributes: {
              id: hoveredCandidate.id,
              routeId: hoveredCandidate.routeId,
            },
          })
        )
      }
    }

    layer.addMany(graphics)
  }, [candidates, selectedRouteId, hoveredRouteId])

  // Zoom to graphics only when candidates change (not on hover)
  useEffect(() => {
    const layer = layerRef.current
    if (!layer || candidates.length === 0) return
    zoomToAll?.()
  }, [candidates, zoomToAll])

  // Handle clicks on routes
  useEffect(() => {
    const view = context?.mainMap?.view
    const layer = layerRef.current
    if (!view || !layer || !onRouteClick) return

    const handle = view.on("click", async (event) => {
      const response = await view.hitTest(event, { include: [layer] })
      const hit = response.results.find(
        (r) => r.type === "graphic" && r.graphic.layer === layer
      )
      if (hit && hit.type === "graphic") {
        const routeId = hit.graphic.attributes?.routeId as string | undefined
        if (routeId) {
          const candidate = candidates.find((c) => c.routeId === routeId)
          if (candidate) {
            onRouteClick(candidate)
          }
        }
      }
    })

    return () => handle.remove()
  }, [context, candidates, onRouteClick])

  return null
}

export default RouteSearchLayers
