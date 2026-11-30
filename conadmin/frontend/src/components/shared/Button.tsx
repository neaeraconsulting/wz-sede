import { ButtonHTMLAttributes, ReactNode, forwardRef } from "react"
import clsx from "clsx"

type ButtonVariant = "primary" | "secondary" | "outline" | "danger" | "icon"

export interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: ButtonVariant
  icon?: ReactNode
  size?: "sm" | "md" | "lg"
  disabled?: boolean
  onClick?: () => void
  children?: ReactNode
  className?: string
}

const variantClasses: Record<ButtonVariant, string> = {
  primary:
    "bg-action border-solid border-action-outline text-muted-ink shadow-md hover:bg-gray-100 focus:ring-3 focus:ring-light-blue dark:hover:bg-gray-500",
  secondary:
    "bg-transparent text-muted-ink hover:text-ink focus:ring-2 focus:ring-blue-500 dark:hover:text-ink",
  outline:
    "bg-transparent text-muted-ink border border-muted-ink hover:bg-gray-300 hover:text-ink hover:border-ink focus:ring-3 focus:ring-light-blue dark:hover:bg-gray-700",
  danger:
    "bg-red-600 text-white border border-red-600 shadow-sm hover:bg-red-700 focus:ring-2 focus:ring-red-500 dark:bg-red-500 dark:border-red-500 dark:hover:bg-red-600",
  icon: "bg-transparent text-muted-ink border border-transparent hover:bg-gray-100 hover:text-ink hover:border-gray-300 focus:ring-2 focus:ring-gray-300 dark:hover:bg-gray-700 dark:hover:text-white dark:hover:border-gray-600 dark:focus:ring-gray-600 p-2 min-w-[2.5rem] h-10 [&_svg]:w-5 [&_svg]:h-5",
}

const sizeClasses = {
  sm: "py-1 px-2",
  md: "py-2 px-3",
  lg: "p-3",
}

export const Button = forwardRef<HTMLButtonElement, ButtonProps>(
  (
    {
      variant = "primary",
      icon,
      size = "sm",
      children,
      disabled = false,
      className,
      ...rest
    },
    ref
  ) => {
    const base =
      "uppercase inline-flex cursor-pointer justify-center align-text-bottom items-center gap-1 whitespace-nowrap rounded-sm text-xs font-semibold transition-all disabled:cursor-not-allowed disabled:opacity-50 [&_svg]:pointer-events-none shrink-0 [&_svg]:shrink-0 outline-none focus-visible:border-ring focus-visible:ring-ring/50 focus-visible:ring-[3px] aria-invalid:ring-destructive/20 dark:aria-invalid:ring-destructive/40 aria-invalid:border-destructive"

    return (
      <button
        ref={ref}
        type={rest.type ?? "button"}
        disabled={disabled}
        className={clsx(
          base,
          variantClasses[variant],
          variant !== "icon" && sizeClasses[size],
          className
        )}
        {...rest}>
        {icon}
        {children}
      </button>
    )
  }
)

Button.displayName = "Button"
