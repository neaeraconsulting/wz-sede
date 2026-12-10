import React from "react"
import * as Popover from "@radix-ui/react-popover"
import { FaInfoCircle } from "react-icons/fa"

export interface InfoPopoverProps {
  message: string
  className?: string
}

const InfoPopover: React.FC<InfoPopoverProps> = ({
  message,
  className = "",
}) => {
  return (
    <Popover.Root>
      <Popover.Trigger asChild>
        <button type="button" className={`cursor-pointer ${className}`}>
          <FaInfoCircle size={16} />
        </button>
      </Popover.Trigger>

      <Popover.Portal>
        <Popover.Content
          className="bg-surface text-ink z-50 max-w-xs rounded-lg border-t-4 border-blue-400 px-3 py-2 text-sm whitespace-normal shadow-xl"
          side="top"
          align="start"
          sideOffset={8}>
          {message}
          <Popover.Arrow />
        </Popover.Content>
      </Popover.Portal>
    </Popover.Root>
  )
}

export default InfoPopover
