import type { AppRole } from "@client-api"
import { createContext } from "react"

export interface UserContextValue {
  isLoading: boolean
  isAuthenticated: boolean
  displayName: string | null
  loginUrl: string | null
  roles: AppRole[]
  hasRole: (role: AppRole) => boolean
  canEdit: boolean
  isSigningOut: boolean
  signOut: () => Promise<void>
}

export const UserContext = createContext<UserContextValue | undefined>(
  undefined
)
