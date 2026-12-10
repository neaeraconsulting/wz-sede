import {
  Control,
  useController,
  RegisterOptions,
  FieldValues,
  Path,
  PathValue,
} from "react-hook-form"

interface RadioOption {
  value: string
  label: string
}

export interface RadioGroupProps<TFieldValues extends FieldValues> {
  name: Path<TFieldValues>
  legend: string
  options: RadioOption[]
  control: Control<TFieldValues>
  rules?: RegisterOptions<TFieldValues, Path<TFieldValues>>
  defaultValue?: PathValue<TFieldValues, Path<TFieldValues>>
}

const RadioGroup = <TFieldValues extends FieldValues>({
  name,
  legend,
  options,
  control,
  rules,
  defaultValue,
}: RadioGroupProps<TFieldValues>) => {
  const {
    field,
    fieldState: { error },
  } = useController({
    name,
    control,
    rules,
    defaultValue,
  })

  return (
    <fieldset>
      <legend className="block text-sm font-medium text-neutral-700 dark:text-white">
        {legend}
      </legend>
      <div className="mt-2 flex items-center space-x-6">
        {options.map((opt) => (
          <label
            key={opt.value}
            className="inline-flex cursor-pointer items-center">
            <input
              type="radio"
              {...field}
              value={opt.value}
              checked={field.value === opt.value}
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

export default RadioGroup
