export type SpatialRef = {
  wkid?: number
  latestWkid?: number
}

export type CandidateAttributes = {
  ShortLabel?: string
  Route?: string
  Highways?: string
}

export type CandidateLocation = {
  x: number
  y: number
  spatialReference?: SpatialRef
}

export type RouteMilepostCandidate = {
  address: string
  score?: number
  attributes: CandidateAttributes
  location?: CandidateLocation
  extent?: unknown
}

export type GeocodeResponse = {
  spatialReference?: SpatialRef
  candidates: RouteMilepostCandidate[]
}
