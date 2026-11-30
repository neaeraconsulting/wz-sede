import React, { useCallback, useEffect, useMemo, useRef } from "react"
import FeatureLayer from "@arcgis/core/layers/FeatureLayer"
import {
  FieldDeviceDto,
  FieldDeviceDtoStatusEnum as DeviceStatus,
} from "@client-api"

import GeoJsonLayer from "./generic/GeoJsonLayer"
import { useMapState, useLegendSection } from "../../context/MapContext"
import { buildFieldDeviceGeoJsonBuckets } from "../../utils/geometry/GeoJson"
import { fieldDeviceTypeRenderer } from "../../utils/mapping/Renderers"
import {
  DEVICE_STATUS_LEGEND,
  DEVICE_TYPE_LEGEND,
} from "../../utils/mapping/LegendConfig"
import { Feature } from "../../utils/geometry/types"

interface FieldDevicesLayersProps {
  devices: FieldDeviceDto[]
  highlightedDeviceId: string | null
  setHighlightedDeviceId: (id: string | null) => void
}

const DEVICE_STATUSES = [
  { key: "ok", status: DeviceStatus.Ok, title: "Active Field Devices" },
  {
    key: "warning",
    status: DeviceStatus.Warning,
    title: "Warning Field Devices",
  },
  {
    key: "error",
    status: DeviceStatus.Error,
    title: "Error Field Devices",
  },
  {
    key: "unknown",
    status: DeviceStatus.Unknown,
    title: "Unknown Field Devices",
  },
] as const

const FieldDevicesLayers: React.FC<FieldDevicesLayersProps> = ({
  devices,
  highlightedDeviceId,
  setHighlightedDeviceId,
}) => {
  useLegendSection("device-status", DEVICE_STATUS_LEGEND)
  useLegendSection("device-types", DEVICE_TYPE_LEGEND)

  const { isReady, context } = useMapState()
  const clickableLayersRef = useRef(new Set<FeatureLayer>())

  const registerLayer = useCallback((layer: FeatureLayer) => {
    clickableLayersRef.current.add(layer)
  }, [])

  const unregisterLayer = useCallback((layer: FeatureLayer) => {
    clickableLayersRef.current.delete(layer)
  }, [])

  const { baseDevices, highlightedDevice } = useMemo(() => {
    if (!highlightedDeviceId) {
      return { baseDevices: devices, highlightedDevice: null }
    }

    let highlighted: FieldDeviceDto | null = null
    const base: FieldDeviceDto[] = []

    for (const device of devices) {
      if (device.id === highlightedDeviceId) highlighted = device
      else base.push(device)
    }

    return { baseDevices: base, highlightedDevice: highlighted }
  }, [devices, highlightedDeviceId])

  const baseGeoJson = useMemo(
    () => buildFieldDeviceGeoJsonBuckets(baseDevices),
    [baseDevices]
  )

  const highlightedGeoJson = useMemo(
    () =>
      highlightedDevice
        ? buildFieldDeviceGeoJsonBuckets([highlightedDevice])
        : null,
    [highlightedDevice]
  )

  const view = context?.view ?? null

  useEffect(() => {
    if (!view) return

    const handle = view.on("click", async (event) => {
      const include = Array.from(clickableLayersRef.current)
      if (!include.length) return

      const response = await view.hitTest(event, { include })

      const match = response.results.find(
        (result): result is __esri.GraphicHit =>
          "graphic" in result &&
          !!result.graphic &&
          result.graphic.attributes?.id != null
      )

      const deviceId = match?.graphic.attributes?.id
      if (deviceId != null) setHighlightedDeviceId(deviceId)
    })

    return () => handle.remove()
  }, [view, setHighlightedDeviceId])

  if (!isReady || !context) return null

  const { mainMap } = context
  const faded = highlightedDeviceId != null

  const renderBucket = (
    features: Feature[] | null,
    status: DeviceStatus,
    title: string,
    opts?: { faded?: boolean }
  ) => {
    if (!features) return null
    return (
      <GeoJsonLayer
        key={`${title}:${status}`}
        mainMap={mainMap}
        features={features}
        title={title}
        renderer={fieldDeviceTypeRenderer(status, opts)}
        onLayerCreated={registerLayer}
        onLayerRemoved={unregisterLayer}
      />
    )
  }

  return (
    <>
      {/* Base devices */}
      {DEVICE_STATUSES.map(({ key, status, title }) =>
        renderBucket(baseGeoJson[key], status, title, { faded })
      )}

      {/* Highlighted device */}
      {highlightedGeoJson &&
        DEVICE_STATUSES.map(({ key, status }) =>
          renderBucket(
            highlightedGeoJson[key],
            status,
            "Highlighted Field Device"
          )
        )}
    </>
  )
}

export default FieldDevicesLayers
