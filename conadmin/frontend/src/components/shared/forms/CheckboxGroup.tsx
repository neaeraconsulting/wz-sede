import {
  Control,
  FieldValues,
  Path,
  PathValue,
  RegisterOptions,
  useController,
} from "react-hook-form"

type UnpackedArray<T> = T extends Array<infer U> ? U : never

export interface CheckboxGroupProps<
  TFieldValues extends FieldValues,
  TName extends Path<TFieldValues>,
> {
  name: TName
  legend: string
  options: Array<{
    value: UnpackedArray<PathValue<TFieldValues, TName>>
    label: string
  }>
  control: Control<TFieldValues>
  rules?: RegisterOptions<TFieldValues, TName>
}

const CheckboxGroup = <
  TFieldValues extends FieldValues,
  TName extends Path<TFieldValues>,
>({
  name,
  legend,
  options,
  control,
  rules,
}: CheckboxGroupProps<TFieldValues, TName>) => {
  type OptionValue = UnpackedArray<PathValue<TFieldValues, TName>>

  const {
    field: { value, onChange },
    fieldState: { error },
  } = useController<TFieldValues, TName>({
    name,
    control,
    rules,
    defaultValue: [] as PathValue<TFieldValues, TName>,
  })

  const selected = (value as OptionValue[]) || []

  const toggle = (v: OptionValue) => {
    const next = selected.includes(v)
      ? selected.filter((x) => x !== v)
      : [...selected, v]
    onChange(next as PathValue<TFieldValues, TName>)
  }

  return (
    <fieldset>
      <legend className="block text-sm font-medium">{legend}</legend>

      <div className="mt-2 flex items-center space-x-6">
        {options.map((opt) => (
          <label
            key={String(opt.value)}
            className="inline-flex cursor-pointer items-center">
            <input
              type="checkbox"
              value={String(opt.value)}
              checked={selected.includes(opt.value)}
              onChange={() => toggle(opt.value)}
              className="peer accent-med-blue focus:ring-med-blue dark:accent-light-blue cursor-pointer"
            />
            <span className="ml-2 text-neutral-700 peer-checked:font-bold dark:text-white">
              {opt.label}
            </span>
          </label>
        ))}
      </div>

      {error && (
        <p className="form-error-message mt-1 text-sm" role="alert">
          {error.message}
        </p>
      )}
    </fieldset>
  )
}

export default CheckboxGroup
