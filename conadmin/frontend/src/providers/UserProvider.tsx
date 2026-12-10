import { AppRole, type AuthSession } from "@client-api"
import {
  type ReactNode,
  useCallback,
  useEffect,
  useMemo,
  useRef,
  useState,
} from "react"
import { UserContext, type UserContextValue } from "../context/UserContext"
import { useApi } from "../hooks/useApi"

interface UserProviderProps {
  children: ReactNode
}

export const CAN_EDIT_OVERRIDE_STORAGE_KEY = "conadmin.debug.canEdit"

const apiBasePath = import.meta.env.DEV
  ? ""
  : (import.meta.env.VITE_API_URL ?? "")

/**
 * Browser-only edit-permission UI override (available in development and production):
 * localStorage.setItem("conadmin.debug.canEdit", "true"); location.reload()
 * localStorage.setItem("conadmin.debug.canEdit", "false"); location.reload()
 * localStorage.removeItem("conadmin.debug.canEdit"); location.reload()
 *
 * This changes presentation only. The server remains authoritative for every
 * protected operation.
 */
const readCanEditOverride = (): boolean | null => {
  try {
    const value = window.localStorage
      .getItem(CAN_EDIT_OVERRIDE_STORAGE_KEY)
      ?.trim()
      .toLowerCase()

    if (value === "true") return true
    if (value === "false") return false
  } catch {
    // Storage can be unavailable under restrictive browser privacy settings.
  }

  return null
}

export const UserProvider = ({ children }: UserProviderProps) => {
  const { authSessionApi } = useApi()
  const sessionRequest = useRef<Promise<AuthSession> | null>(null)
  const [session, setSession] = useState<AuthSession | null>(null)
  const [isLoading, setIsLoading] = useState(true)
  const [isSigningOut, setIsSigningOut] = useState(false)

  useEffect(() => {
    let active = true
    sessionRequest.current ??= authSessionApi.getAuthSession()
    sessionRequest.current
      .then((authSession) => {
        if (active) setSession(authSession)
      })
      .catch(() => {
        if (active) setSession(null)
      })
      .finally(() => {
        if (active) setIsLoading(false)
      })

    return () => {
      active = false
    }
  }, [authSessionApi])

  const roleSet = useMemo(
    () => new Set<AppRole>(session?.roles ?? []),
    [session?.roles]
  )
  const hasRole = useCallback((role: AppRole) => roleSet.has(role), [roleSet])
  const canEdit = useMemo(
    () => readCanEditOverride() ?? hasRole(AppRole.Editor),
    [hasRole]
  )

  const signOut = useCallback(async () => {
    setIsSigningOut(true)
    try {
      await authSessionApi.logout()
      setSession({
        authenticated: false,
        displayName: null,
        roles: [],
        loginUrl: "/oauth2/authorization/oidc",
      })
    } finally {
      setIsSigningOut(false)
    }
  }, [authSessionApi])

  const value = useMemo<UserContextValue>(
    () => ({
      isLoading,
      isAuthenticated: session?.authenticated ?? false,
      displayName: session?.displayName ?? null,
      loginUrl: session?.loginUrl ? `${apiBasePath}${session.loginUrl}` : null,
      roles: session?.roles ?? [],
      hasRole,
      canEdit,
      isSigningOut,
      signOut,
    }),
    [hasRole, isLoading, isSigningOut, canEdit, session, signOut]
  )

  return <UserContext.Provider value={value}>{children}</UserContext.Provider>
}
