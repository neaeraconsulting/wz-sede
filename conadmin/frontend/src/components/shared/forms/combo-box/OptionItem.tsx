import React from "react"
import { BiCheck } from "react-icons/bi"
import { ComboBoxOption, Primitive } from "./types"
import { cx } from "../../../../utils/styleHelpers"

type OptionItemProps<T extends Primitive> = {
  id: string
  opt: ComboBoxOption<T>
  active: boolean
  selected: boolean
  onSelect: (v: T) => void
  onHover: () => void
}

const OptionItem = <T extends Primitive>({
  id,
  opt,
  active,
  selected,
  onSelect,
  onHover,
}: OptionItemProps<T>) => {
  return (
    <li
      id={id}
      role="option"
      aria-selected={selected}
      className={cx(
        "flex cursor-pointer items-start gap-2 px-3 py-2",
        active ? "bg-gray-100" : "hover:bg-gray-100",
        selected && "font-semibold"
      )}
      onMouseDown={(e) => e.preventDefault()}
      onClick={() => onSelect(opt.value)}
      onMouseEnter={onHover}>
      {selected ? (
        <BiCheck className="mt-0.5 shrink-0" />
      ) : (
        <span className="w-4" />
      )}
      <div className="min-w-0">
        <div className="truncate">{opt.label}</div>
        {(opt.subLabels?.length ?? 0) > 0 && (
          <div className="mt-0.5 space-y-0.5">
            {opt.subLabels?.map(({ key, value }, idx) => (
              <div
                key={`${key}-${idx}`}
                className="truncate text-sm text-gray-500">
                <span className="font-medium">{key}:</span> {value}
              </div>
            ))}
          </div>
        )}
      </div>
    </li>
  )
}

export default React.memo(OptionItem) as typeof OptionItem
