import { vi } from "vitest"

// spy on expected errors
export const consoleErrorSpy = vi
  .spyOn(console, "error")
  .mockImplementation(() => {})
