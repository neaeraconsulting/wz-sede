import { vi } from "vitest"

export const mockNavigate = vi.fn()

let mockParams: Record<"projectId", string> = { projectId: "1" }

export const setMockParams = (params: Partial<typeof mockParams>) => {
  mockParams = { ...mockParams, ...params }
}

vi.mock("react-router-dom", async () => {
  const actual =
    await vi.importActual<typeof import("react-router-dom")>("react-router-dom")
  return {
    ...actual,
    useNavigate: () => mockNavigate,
    useParams: () => mockParams,
  }
})
