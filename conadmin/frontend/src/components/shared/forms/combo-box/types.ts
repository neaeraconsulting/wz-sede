export type Primitive = string | number

export interface ComboBoxOption<T extends Primitive = string> {
  value: T
  label: string
  subLabels?: Array<{ key: string; value: string }>
}

export interface ComboBoxProps<T extends Primitive = string> {
  id: string
  labelText: string

  // Controlled input text (what the user sees/types)
  inputValue: string
  onInputValueChange: (text: string) => void

  // Controlled selected option value (can be null when nothing selected)
  value?: T | null
  onSelect: (value: T) => void

  options: Array<ComboBoxOption<T>>

  placeholder?: string
  required?: boolean
  error?: string
  className?: string
  background?: "page" | "surface"

  isLoading?: boolean
  loadingText?: string
  noResultsText?: string
  renderFooter?: () => React.ReactNode
  onOptionHover?: (value: T | null) => void
}
