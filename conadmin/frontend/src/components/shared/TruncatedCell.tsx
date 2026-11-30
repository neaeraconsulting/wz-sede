import * as Popover from "@radix-ui/react-popover"
import { MdOutlinePageview } from "react-icons/md"

interface TruncatedCellProps {
  text: string
  className?: string
  container?: HTMLElement | null
  label?: string
  truncateLength?: number
}

export const TruncatedCell = ({
  text,
  className,
  container,
  label,
  truncateLength = 48,
}: TruncatedCellProps) => {
  if (text.length <= truncateLength) {
    return <span className={className}>{text}</span>
  }
  return (
    <Popover.Root>
      <Popover.Trigger asChild>
        <button
          type="button"
          className={`${className ?? ""} inline-flex cursor-pointer items-baseline gap-1 text-left underline decoration-dotted underline-offset-2`}
          title="Click to view full text">
          <MdOutlinePageview
            className="inline-block shrink-0 translate-y-px"
            aria-hidden
          />
          {text.slice(0, truncateLength)}…
        </button>
      </Popover.Trigger>
      <Popover.Portal container={container}>
        <Popover.Content
          side="top"
          align="start"
          sideOffset={4}
          className="bg-surface border-divider-color text-ink z-[100] max-h-48 max-w-sm overflow-y-auto rounded-md border p-3 text-xs break-words shadow-lg">
          {label && (
            <p className="text-muted-ink mb-1.5 font-medium">{label}</p>
          )}
          {text}
          <Popover.Arrow className="fill-surface" />
        </Popover.Content>
      </Popover.Portal>
    </Popover.Root>
  )
}
