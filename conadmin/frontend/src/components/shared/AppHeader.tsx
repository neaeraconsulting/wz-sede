import React from "react"
import ThemeToggleButton from "./ThemeToggleButton"
import { NavLink, useLocation } from "react-router-dom"
import { Menu, MenuButton, MenuItem, MenuItems } from "@headlessui/react"
import { FaChevronDown, FaUser, FaUserAstronaut } from "react-icons/fa"
import { useUser } from "../../hooks/useUser"

const tabs = [
  { name: "Construction Projects", to: "/projects" },
  { name: "HQ IPD", to: "/ipds" },
  { name: "Live Feeds", to: "/feeds" },
  { name: "Health Check", to: "/health" },
]

const AppHeader: React.FC = () => {
  const { pathname } = useLocation()
  const {
    isAuthenticated,
    displayName,
    loginUrl,
    canEdit,
    isSigningOut,
    signOut,
  } = useUser()

  return (
    <header className="bg-page flex items-center justify-between ps-2 pt-2">
      <nav>
        <div className="flex overflow-x-auto whitespace-nowrap">
          {tabs.map((tab) => {
            // Todo: Clean this logic up
            const isActive =
              tab.to === "/projects"
                ? pathname.startsWith("/projects") ||
                  pathname.startsWith("/field-devices") ||
                  pathname.startsWith("/road-events") ||
                  pathname.startsWith("/pending-road-events")
                : pathname.startsWith(tab.to)

            return (
              <NavLink
                key={tab.name}
                to={tab.to}
                className={[
                  "inline-flex h-12 items-center px-3 whitespace-nowrap focus:outline-none sm:text-base",
                  isActive
                    ? "bg-surface text-ink rounded-t-md font-bold"
                    : "text-muted-ink hover:text-ink bg-transparent",
                ].join(" ")}>
                {tab.name}
              </NavLink>
            )
          })}
        </div>
      </nav>

      <h2 className="absolute left-1/2 hidden -translate-x-1/2 font-bold xl:block">
        Construction Administration
      </h2>

      <div className="flex items-center">
        {isAuthenticated ? (
          <Menu as="div" className="relative me-4">
            <MenuButton className="text-ink hover:bg-surface focus-visible:ring-light-blue flex cursor-pointer items-center gap-2 rounded border border-transparent px-3 py-2 text-sm font-medium focus:outline-none focus-visible:ring-2">
              {canEdit ? (
                <FaUserAstronaut aria-label="Editor" className="text-base" />
              ) : (
                <FaUser aria-label="Standard user" className="text-sm" />
              )}
              {displayName}
              <FaChevronDown aria-hidden="true" className="text-xs" />
            </MenuButton>
            <MenuItems className="bg-surface absolute right-0 z-50 mt-1 w-36 rounded border border-gray-400 p-1 shadow-lg focus:outline-none dark:border-gray-600">
              <MenuItem>
                <button
                  type="button"
                  disabled={isSigningOut}
                  onClick={signOut}
                  className="text-ink w-full cursor-pointer rounded px-3 py-2 text-left text-sm disabled:cursor-not-allowed disabled:opacity-50 data-[focus]:bg-gray-300 dark:data-[focus]:bg-gray-700">
                  {isSigningOut ? "Signing out…" : "Sign out"}
                </button>
              </MenuItem>
            </MenuItems>
          </Menu>
        ) : loginUrl ? (
          <a
            className="text-muted-ink border-muted-ink hover:border-ink hover:text-ink focus-visible:ring-light-blue me-4 rounded border bg-transparent px-3 py-2 text-sm font-medium transition-colors hover:bg-gray-300 focus-visible:ring-2 focus-visible:outline-none dark:hover:bg-gray-700"
            href={loginUrl}>
            Sign in
          </a>
        ) : null}
        <label
          className="text-gray-700 dark:text-white"
          htmlFor="ToggleDarkMode">
          Dark Mode
        </label>
        <ThemeToggleButton />
      </div>
    </header>
  )
}
export default AppHeader
