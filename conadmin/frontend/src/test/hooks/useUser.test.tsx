import { AppRole, type AuthSession } from "@client-api"
import { act, renderHook, waitFor } from "@testing-library/react"
import type { ReactNode } from "react"
import { beforeEach, describe, expect, it, vi } from "vitest"
import { useUser } from "../../hooks/useUser"
import {
  CAN_EDIT_OVERRIDE_STORAGE_KEY,
  UserProvider,
} from "../../providers/UserProvider"

const apiMocks = vi.hoisted(() => ({
  getAuthSession: vi.fn(),
  logout: vi.fn(),
}))

const storageValues = new Map<string, string>()
const localStorageMock = {
  clear: () => storageValues.clear(),
  getItem: (key: string) => storageValues.get(key) ?? null,
  key: (index: number) => [...storageValues.keys()][index] ?? null,
  removeItem: (key: string) => storageValues.delete(key),
  setItem: (key: string, value: string) => storageValues.set(key, value),
  get length() {
    return storageValues.size
  },
} as Storage

vi.mock("../../hooks/useApi", () => ({
  useApi: () => ({ authSessionApi: apiMocks }),
}))

const wrapper = ({ children }: { children: ReactNode }) => (
  <UserProvider>{children}</UserProvider>
)

describe("useUser", () => {
  beforeEach(() => {
    Object.defineProperty(window, "localStorage", {
      configurable: true,
      value: localStorageMock,
    })
    apiMocks.getAuthSession.mockReset()
    apiMocks.logout.mockReset()
    window.localStorage.clear()
  })

  it("loads the authenticated user", async () => {
    apiMocks.getAuthSession.mockResolvedValue({
      authenticated: true,
      displayName: "Editor User",
      loginUrl: null,
      roles: [AppRole.Editor],
    } satisfies AuthSession)

    const { result } = renderHook(() => useUser(), { wrapper })

    await waitFor(() => expect(result.current.isLoading).toBe(false))
    expect(result.current).toMatchObject({
      isAuthenticated: true,
      displayName: "Editor User",
      roles: [AppRole.Editor],
      canEdit: true,
    })
    expect(result.current.hasRole(AppRole.Editor)).toBe(true)
    expect(apiMocks.getAuthSession).toHaveBeenCalledOnce()
  })

  it("owns sign out and updates the user", async () => {
    apiMocks.getAuthSession.mockResolvedValue({
      authenticated: true,
      displayName: "Editor User",
      loginUrl: null,
      roles: [AppRole.Editor],
    } satisfies AuthSession)
    apiMocks.logout.mockResolvedValue(undefined)

    const { result } = renderHook(() => useUser(), { wrapper })
    await waitFor(() => expect(result.current.isLoading).toBe(false))

    await act(() => result.current.signOut())

    expect(result.current).toMatchObject({
      isAuthenticated: false,
      displayName: null,
      roles: [],
      canEdit: false,
      loginUrl: "/oauth2/authorization/oidc",
    })
    expect(apiMocks.logout).toHaveBeenCalledOnce()
  })

  it("cannot edit without the EDITOR role", async () => {
    apiMocks.getAuthSession.mockResolvedValue({
      authenticated: true,
      displayName: "Standard User",
      loginUrl: null,
      roles: [],
    } satisfies AuthSession)

    const { result } = renderHook(() => useUser(), { wrapper })

    await waitFor(() => expect(result.current.isLoading).toBe(false))
    expect(result.current.canEdit).toBe(false)
    expect(result.current.hasRole(AppRole.Editor)).toBe(false)
  })

  it("can force the editor presentation on without changing session roles", async () => {
    window.localStorage.setItem(CAN_EDIT_OVERRIDE_STORAGE_KEY, "true")
    apiMocks.getAuthSession.mockResolvedValue({
      authenticated: true,
      displayName: "Standard User",
      loginUrl: null,
      roles: [],
    } satisfies AuthSession)

    const { result } = renderHook(() => useUser(), { wrapper })

    await waitFor(() => expect(result.current.isLoading).toBe(false))
    expect(result.current.canEdit).toBe(true)
    expect(result.current.roles).toEqual([])
    expect(result.current.hasRole(AppRole.Editor)).toBe(false)
  })

  it("can force the standard-user presentation for an editor session", async () => {
    window.localStorage.setItem(CAN_EDIT_OVERRIDE_STORAGE_KEY, "false")
    apiMocks.getAuthSession.mockResolvedValue({
      authenticated: true,
      displayName: "Editor User",
      loginUrl: null,
      roles: [AppRole.Editor],
    } satisfies AuthSession)

    const { result } = renderHook(() => useUser(), { wrapper })

    await waitFor(() => expect(result.current.isLoading).toBe(false))
    expect(result.current.canEdit).toBe(false)
    expect(result.current.roles).toEqual([AppRole.Editor])
    expect(result.current.hasRole(AppRole.Editor)).toBe(true)
  })
})
