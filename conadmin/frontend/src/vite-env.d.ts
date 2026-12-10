/// <reference types="vite/client" />
/// <reference types="@arcgis/map-components/types/react" />
/// <reference types="@esri/calcite-components/types/react" />

interface ImportMetaEnv {
  readonly VITE_GIS_ROUTE_LAYER_URL?: string
  readonly VITE_GIS_MEASURE_TO_GEOMETRY_URL?: string
  readonly VITE_GIS_ROUTE_FIELDS?: string
}
