import * as Select from "@radix-ui/react-select"
import { BiCheck, BiChevronDown, BiChevronUp } from "react-icons/bi"
import {
  Control,
  useController,
  RegisterOptions,
  FieldValues,
  Path,
  PathValue,
} from "react-hook-form"

export interface FloatingLabelSelectProps<
  TFieldValues extends FieldValues,
  TName extends Path<TFieldValues>,
> {
  parser?: (raw: string) => PathValue<TFieldValues, TName>
  name: TName
  control: Control<TFieldValues>
  rules?: RegisterOptions<TFieldValues, TName>
  id: string
  labelText: string
  placeholder: string
  required?: boolean
  options: Array<{
    value: PathValue<TFieldValues, TName>
    label: string
  }>
  className?: string
  parentClassName?: string
  background?: "page" | "surface"
}

const FloatingLabelSelect = <
  TFieldValues extends FieldValues,
  TName extends Path<TFieldValues>,
>({
  parser,
  name,
  control,
  rules,
  id,
  labelText,
  placeholder,
  required = false,
  options,
  className = "",
  parentClassName = "",
  background = "surface",
}: FloatingLabelSelectProps<TFieldValues, TName>) => {
  const {
    field,
    fieldState: { error },
  } = useController({
    name,
    control,
    rules,
  })

  const handleChange = (raw: string) => {
    const parsed = parser ? parser(raw) : raw
    field.onChange(parsed)
  }

  const bgClass = background === "page" ? "bg-page" : "bg-surface"
  const bgInverseClass = background === "page" ? "bg-surface" : "bg-page"

  return (
    <div className={"relative " + parentClassName}>
      <fieldset
        className={`group/floatingSelect form-border relative rounded-md ${bgClass} overflow-hidden transition-colors ${
          error
            ? "form-error-border form-error-focus-border form-error-focus-ring"
            : "form-focus-border"
        }`}>
        <legend
          className={`ml-2 px-1 text-sm font-medium drop-shadow-sm transition-all ${
            error ? "form-error-text" : ""
          } group-focus-within/floatingSelect:font-bold ${
            error
              ? "form-error-focus-text group-focus-within/floatingSelect:drop-shadow-md"
              : "form-focus-text group-focus-within/floatingSelect:drop-shadow-md"
          }`}>
          <label htmlFor={id} data-invalid={error ? true : undefined}>
            {labelText}
          </label>
          {required && (
            <span aria-hidden="true" className="ml-0.5">
              *
            </span>
          )}
        </legend>
        <Select.Root
          value={field.value?.toString() || ""}
          onValueChange={handleChange}>
          <Select.Trigger
            id={id}
            aria-required={required}
            aria-invalid={error ? true : undefined}
            data-invalid={error ? true : undefined}
            className={`form-input-text flex w-full cursor-pointer items-center justify-between border-0 bg-transparent px-3 pb-2 text-left focus:ring-0 focus:outline-none data-[invalid]:text-red-500 ${className}`}>
            <Select.Value placeholder={placeholder} />
            <Select.Icon>
              <BiChevronDown
                data-invalid={error ? true : undefined}
                className="h-5 w-5 data-[invalid]:text-red-500"
              />
            </Select.Icon>
          </Select.Trigger>

          <Select.Portal>
            <Select.Content
              className={`text-ink absolute z-50 mt-1 w-full rounded-md shadow-lg ${bgClass}`}>
              <Select.ScrollUpButton className="flex h-6 items-center justify-center">
                <BiChevronUp className="h-6 w-6" />
              </Select.ScrollUpButton>

              <Select.Viewport className="cursor-pointer p-2">
                {options.map((opt) => (
                  <Select.Item
                    key={opt.value}
                    value={opt.value.toString()}
                    className={`data-[state=checked]:${bgInverseClass} hover:${bgInverseClass} flex cursor-pointer items-center rounded-sm px-2 py-2 select-none data-[state=checked]:font-bold`}>
                    <Select.ItemIndicator>
                      <BiCheck className="h-6 w-6 pe-1" />
                    </Select.ItemIndicator>
                    <Select.ItemText>{opt.label}</Select.ItemText>
                  </Select.Item>
                ))}
              </Select.Viewport>

              <Select.ScrollDownButton className="flex h-6 items-center justify-center">
                <BiChevronDown className="h-6 w-6" />
              </Select.ScrollDownButton>
            </Select.Content>
          </Select.Portal>
        </Select.Root>
      </fieldset>
      {error && (
        <p className="form-error-message ms-2 mt-1 text-sm" role="alert">
          {error.message}
        </p>
      )}
    </div>
  )
}

export default FloatingLabelSelect
