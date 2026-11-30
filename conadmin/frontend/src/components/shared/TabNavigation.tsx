import { NavLink } from "react-router-dom"

interface TabNavigationProps {
  tabs?: Array<{
    path: string
    label: string
  }>
}

// TODO: Add support for count badges on tabs, specifically for Pending tab
const defaultTabs = [
  { path: "/projects", label: "PROJECTS" },
  { path: "/road-events", label: "ROAD EVENTS" },
  { path: "/field-devices", label: "DEVICES" },
  { path: "/pending-road-events", label: "PENDING" },
]

const TabNavigation = ({ tabs = defaultTabs }: TabNavigationProps) => {
  return (
    <div className="mt-3 flex overflow-x-auto overflow-y-hidden whitespace-nowrap">
      {tabs.map((tab) => (
        <NavLink
          key={tab.path}
          to={tab.path}
          className={({ isActive }) =>
            isActive ? "body-tab active font-bold" : "body-tab"
          }>
          {tab.label}
        </NavLink>
      ))}
    </div>
  )
}

export default TabNavigation
