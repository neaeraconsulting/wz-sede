import { useEffect, useRef, useState } from "react"
import { createPortal } from "react-dom"
import Expand from "@arcgis/core/widgets/Expand"
import { useMapState, LegendItem } from "../../context/MapContext"
import { Colors, colorToRgbaCssString } from "../../utils/mapping/Colors"

const Swatch = ({ item }: { item: LegendItem }) => {
  const { Icon, color, borderColor, swatch } = item

  if (swatch === "line") {
    return (
      <span className="flex items-center gap-1">
        <span
          className="inline-block h-0.5 w-4 rounded"
          style={{ backgroundColor: color }}
        />
        {Icon && (
          <span
            className="inline-flex h-4 w-4 items-center justify-center rounded-full"
            style={{ backgroundColor: color }}>
            <Icon size={10} color={colorToRgbaCssString(Colors.black)} />
          </span>
        )}
      </span>
    )
  }

  if (color) {
    return (
      <span
        className="inline-flex h-4 w-4 shrink-0 items-center justify-center rounded-full"
        style={{
          backgroundColor: color,
          border: borderColor ? `2px solid ${borderColor}` : undefined,
        }}>
        {Icon && <Icon size={10} color={colorToRgbaCssString(Colors.black)} />}
      </span>
    )
  }

  if (Icon) {
    return <Icon size={12} className="shrink-0 opacity-70" />
  }

  return null
}

export const MapLegend = () => {
  const { context, legendSections } = useMapState()
  const view = context?.view ?? null
  const [container, setContainer] = useState<HTMLDivElement | null>(null)
  const expandRef = useRef<Expand | null>(null)

  useEffect(() => {
    if (!view) return

    const el = document.createElement("div")
    setContainer(el)

    const expand = new Expand({
      view,
      content: el,
      expandIcon: "legend",
      collapseIcon: "legend",
      label: "Map Legend",
      expanded: false,
    })

    view.ui.add(expand, "bottom-right")
    expandRef.current = expand

    return () => {
      view.ui.remove(expand)
      expand.destroy()
      expandRef.current = null
      setContainer(null)
    }
  }, [view])

  useEffect(() => {
    if (expandRef.current) {
      expandRef.current.visible = legendSections.size > 0
    }
  }, [legendSections])

  if (!container || legendSections.size === 0) return null

  return createPortal(
    <div className="esri-widget space-y-3 p-3 text-xs">
      {Array.from(legendSections.values()).map((section) => (
        <div key={section.title}>
          <h4 className="mb-1.5 font-semibold">{section.title}</h4>
          <div
            className={
              section.grid ? "grid grid-cols-2 gap-x-2 gap-y-1" : "space-y-1"
            }>
            {section.items.map((item) => (
              <div key={item.label} className="flex items-center gap-2">
                <Swatch item={item} />
                <span className="truncate">{item.label}</span>
              </div>
            ))}
          </div>
        </div>
      ))}
    </div>,
    container
  )
}
