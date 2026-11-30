import CIMSymbol from "@arcgis/core/symbols/CIMSymbol"
import { iconToDataUrl } from "./iconConverter"
import { FaCircle } from "react-icons/fa6"
import Color from "@arcgis/core/Color"
import { IconType } from "react-icons"
import { Colors } from "./Colors"

interface PointSymbolOptions {
  icon: IconType
  iconSize?: number
  iconColor?: Color
  backgroundColor?: Color
  backgroundSize?: number
  borderColor?: Color
  borderSize?: number
}

type CIMConstructorParam = NonNullable<
  ConstructorParameters<typeof CIMSymbol>[0]
>
type CIMPointSymbolProps = NonNullable<
  NonNullable<CIMConstructorParam["data"]>["symbol"]
>
type CIMSymbolLayer = CIMPointSymbolProps["symbolLayers"]
/**
 * Build a CIMPointSymbol with a colored circle background and an SVG/PNG icon.
 */
export function buildCIMPointSymbol({
  icon: IconType,
  iconSize = 24,
  iconColor = Colors.black,
  backgroundColor = Colors.white,
  backgroundSize = 32,
  borderColor = Colors.red,
  borderSize = 1,
}: PointSymbolOptions): CIMSymbol {
  const symbolLayers: CIMSymbolLayer = []

  const iconUrl = iconToDataUrl(IconType, {
    size: iconSize * 2, // double for crispness
    color: iconColor.toHex(),
  })
  symbolLayers.push({
    type: "CIMPictureMarker",
    enable: true,
    url: iconUrl,
    size: iconSize,
  })

  // 2) Fill circle
  const fillUrl = iconToDataUrl(FaCircle, {
    size: backgroundSize,
    color: backgroundColor.toHex(),
  })
  symbolLayers.push({
    type: "CIMPictureMarker",
    enable: true,
    url: fillUrl,
    size: backgroundSize,
  })

  if (borderSize > 0) {
    const ringDiameter = backgroundSize + borderSize * 1.25
    const ringUrl = iconToDataUrl(FaCircle, {
      size: ringDiameter,
      color: borderColor.toHex(),
    })

    symbolLayers.push({
      type: "CIMPictureMarker",
      enable: true,
      url: ringUrl,
      size: ringDiameter,
    })
  }

  // 3) Center icon
  return new CIMSymbol({
    data: {
      type: "CIMSymbolReference",
      symbol: {
        type: "CIMPointSymbol",
        symbolLayers,
      },
    },
  })
}
