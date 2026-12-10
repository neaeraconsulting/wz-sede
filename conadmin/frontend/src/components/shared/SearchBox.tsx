import React from "react"
import { FaSearch } from "react-icons/fa"

export interface SearchBoxProps {
  value: string
  onChange: (value: string) => void
  placeholder?: string
  disabled?: boolean
  className?: string
  width?: string
}

const SearchBox: React.FC<SearchBoxProps> = ({
  value,
  onChange,
  placeholder = "Search...",
  disabled = false,
  className = "",
  width = "w-80",
}) => {
  return (
    <div
      className={`relative ${width} rounded shadow-md hover:shadow-lg ${className}`}>
      <input
        type="text"
        value={value}
        onChange={(e) => onChange(e.target.value)}
        placeholder={placeholder}
        disabled={disabled}
        className="peer focus:border-med-blue w-full rounded bg-zinc-50 p-1.5 pl-9 text-sm text-gray-700 focus:outline-none disabled:cursor-not-allowed disabled:bg-gray-200 disabled:text-gray-500 dark:bg-neutral-700 dark:text-white disabled:dark:bg-neutral-700"
      />
      <FaSearch className="absolute top-1/2 left-2 -translate-y-1/2 text-gray-700 peer-disabled:cursor-not-allowed peer-disabled:text-gray-400 dark:text-white dark:peer-disabled:text-neutral-400" />
    </div>
  )
}

export default SearchBox
