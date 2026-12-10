import { useMemo, useState } from "react"
import {
  Control,
  Controller,
  FieldValues,
  Path,
  useWatch,
} from "react-hook-form"
import type { RoadSubEventPutDtoLayerTypeEnum as LayerType } from "@client-api"
import { ComboBox } from "./combo-box/ComboBox"
import { useDelays } from "../../../hooks/lookups/useDelays"

interface DelayComboBoxProps<TFieldValues extends FieldValues> {
  control: Control<TFieldValues>
  name: Path<TFieldValues>
  background?: "page" | "surface"
  layerType?: LayerType
  error?: string
}

export const DelayComboBox = <TFieldValues extends FieldValues>({
  control,
  name,
  background = "page",
  layerType,
  error,
}: DelayComboBoxProps<TFieldValues>) => {
  const [searchTerm, setSearchTerm] = useState<string | null>(null)
  const { options, delays, loading } = useDelays(layerType)
  const delayCode = useWatch({ control, name })

  const inputValue = useMemo(() => {
    if (searchTerm !== null) return searchTerm
    if (delayCode != null) {
      return (
        options.find((o) => o.value === delayCode)?.label ??
        delays.find((d) => d.code === delayCode)?.shortDesc ??
        ""
      )
    }
    return ""
  }, [searchTerm, delayCode, options, delays])

  const filteredOptions = useMemo(
    () =>
      searchTerm
        ? options.filter((o) =>
            o.label.toLowerCase().includes(searchTerm.toLowerCase())
          )
        : options,
    [options, searchTerm]
  )

  return (
    <Controller
      control={control}
      name={name}
      rules={{
        validate: (value) => {
          if (value == null || loading) return true
          return (
            options.some((o) => o.value === value) ||
            "Delay code is not valid for the selected road event type"
          )
        },
      }}
      render={({ field: { value, onChange } }) => (
        <ComboBox<number>
          id="delay-code"
          labelText="Delay"
          value={value ?? null}
          inputValue={inputValue}
          onInputValueChange={setSearchTerm}
          onSelect={(val) => {
            onChange(val)
            setSearchTerm(null)
          }}
          placeholder="Select delay"
          options={filteredOptions}
          isLoading={loading}
          background={background}
          error={error}
        />
      )}
    />
  )
}
