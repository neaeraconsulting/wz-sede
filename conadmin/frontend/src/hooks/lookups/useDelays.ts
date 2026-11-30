import { useCallback, useMemo } from "react"
import type {
  DelayGetDto,
  RoadSubEventPutDtoLayerTypeEnum as LayerType,
} from "@client-api"
import { useRemoteData } from "../useRemoteData"
import { useApi } from "../useApi"
import type { ComboBoxOption } from "../../components/shared/forms/combo-box/types"
import { DELAY_CODES_BY_LAYER_TYPE } from "../../utils/road-sub-event/validation"

/**
 * Hook to fetch enabled delay choices and return them as ComboBox options.
 * Pass layerType to restrict results to delay codes valid for that sub-event type.
 */
export function useDelays(layerType?: LayerType) {
  const { delayApi } = useApi()

  const fetcher = useCallback(
    async (signal: AbortSignal): Promise<DelayGetDto[]> => {
      return delayApi.listDelays({ signal })
    },
    [delayApi]
  )

  const { data, loading, error } = useRemoteData(fetcher)

  const options: ComboBoxOption<number>[] = useMemo(() => {
    if (!data) return []

    const allowedCodes = layerType
      ? DELAY_CODES_BY_LAYER_TYPE[layerType]
      : undefined

    return data
      .filter(
        (delay): delay is DelayGetDto & { code: number } =>
          delay.code != null &&
          (allowedCodes == null || allowedCodes.includes(delay.code))
      )
      .map((delay) => ({
        value: delay.code,
        label: delay.shortDesc ?? `Code ${delay.code}`,
        subLabels: delay.description
          ? [{ key: "Desc", value: delay.description }]
          : undefined,
      }))
  }, [data, layerType])

  return {
    options,
    delays: data ?? [],
    loading,
    error,
  }
}
