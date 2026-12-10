import CIMSymbol from "@arcgis/core/symbols/CIMSymbol"
import { iconToDataUrl } from "./iconConverter"
import { FaCircle } from "react-icons/fa6"
import { IconType } from "react-icons"
import { Colors, colorToRgbaCssString } from "./Colors"

/**
 * Build a CIMLineSymbol with a colored circle background and an SVG/PNG icon.
 */
export function buildCIMLineSymbol(
  icon: IconType,
  {
    strokeColor = Colors.black,
    strokeWidth = 2,
    backgroundColor = Colors.white,
    backgroundSize = 32,
    iconColor = Colors.black,
    iconSize = 24,
  }
) {
  const circleIconUrl = iconToDataUrl(FaCircle, {
    size: backgroundSize,
    color: colorToRgbaCssString(backgroundColor),
  })

  const iconUrl = iconToDataUrl(icon, {
    size: iconSize,
    color: colorToRgbaCssString(iconColor),
  })

  return new CIMSymbol({
    data: {
      type: "CIMSymbolReference",
      symbol: {
        type: "CIMLineSymbol",
        symbolLayers: [
          {
            // Provided Icon
            type: "CIMPictureMarker",
            enable: true,
            url: iconUrl,
            size: iconSize,
            markerPlacement: {
              type: "CIMMarkerPlacementOnLine",
              relativeTo: "LineMiddle",
              angleToLine: false,
            },
          },
          {
            // Circle background
            type: "CIMPictureMarker",
            enable: true,
            url: circleIconUrl,
            size: backgroundSize,
            markerPlacement: {
              type: "CIMMarkerPlacementOnLine",
              relativeTo: "LineMiddle",
              angleToLine: false,
            },
          },
          {
            // Actual GeoJson line
            type: "CIMSolidStroke",
            enable: true,
            width: strokeWidth,
            color: strokeColor.toJSON(), // This should use the .toRgba() method but this property wants 255 for a max alpha channel and .toRgba() returns 0 - 1
          },
        ],
      },
    },
  })
}
