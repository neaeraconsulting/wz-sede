import React from "react"
import { useTheme } from "../../context/ThemeContext"

const ThemeToggleButton: React.FC = () => {
  const { theme, toggleTheme } = useTheme()

  return (
    <label
      htmlFor="ToggleDarkMode"
      className="relative mx-4 block h-8 w-8 cursor-pointer [-webkit-tap-highlight-color:_transparent]">
      <input
        type="checkbox"
        id="ToggleDarkMode"
        className="peer sr-only"
        checked={theme === "dark"}
        onChange={toggleTheme}
      />
      <span className="absolute inset-0 m-auto h-2 rounded-full bg-gray-400"></span>
      <span className="absolute inset-y-0 start-0 m-auto size-4 rounded-full bg-gray-700 transition-[inset-inline-start] peer-checked:start-6 peer-checked:*:scale-0 dark:bg-gray-100"></span>
    </label>
  )
}

export default ThemeToggleButton
