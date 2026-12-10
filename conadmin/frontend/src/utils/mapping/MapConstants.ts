/**
 * Default map configuration constants
 */
export const MAP_DEFAULTS = {
  CENTER: [-107.32414511871119, 43.11622818854866] as [number, number],
  ZOOM: 6,
  BASEMAP: "streets-vector",
  BASEMAP_DARK: "streets-night-vector",
  ESRI_OBJECTID_FIELD: {
    name: "OBJECTID",
    alias: "OBJECTID",
    type: "oid",
  },
} as const
