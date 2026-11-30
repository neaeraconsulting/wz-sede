import { RoadSubEventPutDto } from "@client-api"

export type RoadSubEventFormValues = Omit<
  RoadSubEventPutDto,
  "id" | "geojson" | "milePostStart" | "milePostEnd"
> & {
  id?: number | string
  geojson?: RoadSubEventPutDto["geojson"] | null
  milePostStart?: number
  milePostEnd?: number
}
