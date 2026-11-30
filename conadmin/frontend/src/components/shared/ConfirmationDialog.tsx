import { ReactNode } from "react"
import * as Dialog from "@radix-ui/react-dialog"
import { Button } from "./Button"

export interface ConfirmationDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  title: string
  description: string | ReactNode
  confirmLabel?: string
  cancelLabel?: string
  onConfirm: () => void
  onCancel?: () => void
  variant?: "danger" | "primary"
  isLoading?: boolean
}

export const ConfirmationDialog = ({
  open,
  onOpenChange,
  title,
  description,
  confirmLabel = "Confirm",
  cancelLabel = "Cancel",
  onConfirm,
  onCancel,
  variant = "primary",
  isLoading = false,
}: ConfirmationDialogProps) => {
  const handleCancel = () => {
    if (onCancel) onCancel()
    onOpenChange(false)
  }

  return (
    <Dialog.Root open={open} onOpenChange={onOpenChange}>
      <Dialog.Portal>
        <Dialog.Overlay className="fixed inset-0 z-50 bg-black/50" />
        <Dialog.Content className="bg-surface fixed top-1/3 left-1/2 z-50 w-full max-w-lg -translate-x-1/2 -translate-y-1/2 rounded-lg p-6 shadow-lg focus:outline-none">
          <div className="flex flex-col gap-4">
            <div className="flex flex-col gap-2">
              <Dialog.Title className="text-ink text-lg font-semibold">
                {title}
              </Dialog.Title>
              <Dialog.Description asChild>
                <div className="text-muted-ink text-sm">{description}</div>
              </Dialog.Description>
            </div>

            <div className="flex justify-end gap-2">
              <Button
                variant="outline"
                onClick={handleCancel}
                disabled={isLoading}>
                {cancelLabel}
              </Button>
              <Button
                variant={variant}
                onClick={onConfirm}
                disabled={isLoading}>
                {isLoading ? "Loading..." : confirmLabel}
              </Button>
            </div>
          </div>
        </Dialog.Content>
      </Dialog.Portal>
    </Dialog.Root>
  )
}
