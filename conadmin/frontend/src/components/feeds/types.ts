import type { ReactNode } from "react"
import type { Geometry } from "@client-api"

export interface FeedItem {
  id: string
  title: string
  subtitle: string
  geometry: Geometry
  /** Plain text used for search matching only (not rendered). */
  searchText: string
  /** Glanceable info shown under the title on the closed card. */
  summary: ReactNode
  /** Structured content shown when the card is expanded. */
  details: ReactNode
}
