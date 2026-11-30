import React from "react"
import ReactDOMServer from "react-dom/server"
import type { IconType } from "react-icons"
import type { IconBaseProps } from "react-icons/lib"

/**
 * Convert a React SVG icon (from react-icons) into a data URL.
 */
export function iconToDataUrl(Icon: IconType, props?: IconBaseProps): string {
  // 1. render to raw SVG markup
  const svgString = ReactDOMServer.renderToStaticMarkup(
    React.createElement(Icon, props)
  )

  // 2. URI-encode for utf8
  const uri = encodeURIComponent(svgString)
  return `data:image/svg+xml;utf8,${uri}`
}
