import { useCallback, useEffect, useMemo, useRef, useState } from "react"
import { FaMapMarkerAlt, FaSearch } from "react-icons/fa"
import { FiExternalLink } from "react-icons/fi"
import { MdOutlineRefresh } from "react-icons/md"
import Loader from "../shared/Loader"
import StateMessage from "../shared/StateMessage"
import SearchBox from "../shared/SearchBox"
import TabNavigation from "../shared/TabNavigation"
import { Button } from "../shared/Button"
import ExpandableCard from "../shared/ExpandableCard"
import FeedMapLayers from "./FeedMapLayers"
import feedTabs from "./feedTabs"
import type { FeedItem } from "./types"
import { BASE_PATH } from "@client-api"

const getBasePath = () =>
  import.meta.env.DEV ? BASE_PATH : (import.meta.env.VITE_API_URL ?? "")
interface FeedBrowserProps {
  feedName: string
  itemLabel: string
  items: FeedItem[]
  loading: boolean
  error: Error | null
  refresh: () => void
  rawPath: string
}

const FeedBrowser = ({
  feedName,
  itemLabel,
  items,
  loading,
  error,
  refresh,
  rawPath,
}: FeedBrowserProps) => {
  const [query, setQuery] = useState("")
  const [selectedId, setSelectedId] = useState<string | null>(null)
  const cardRefs = useRef<Map<string, HTMLLIElement>>(new Map())

  const filteredItems = useMemo(() => {
    const normalized = query.trim().toLowerCase()
    if (!normalized) return items
    return items.filter((item) =>
      `${item.title} ${item.subtitle} ${item.searchText}`
        .toLowerCase()
        .includes(normalized)
    )
  }, [items, query])

  const selectItem = useCallback((id: string) => setSelectedId(id), [])

  const toggleItem = useCallback((id: string, open: boolean) => {
    setSelectedId((currentId) =>
      open ? id : currentId === id ? null : currentId
    )
  }, [])

  useEffect(() => {
    if (!selectedId) return
    cardRefs.current.get(selectedId)?.scrollIntoView({
      behavior: "smooth",
      block: "nearest",
    })
  }, [selectedId])

  useEffect(() => {
    if (selectedId && !items.some((item) => item.id === selectedId)) {
      setSelectedId(null)
    }
  }, [items, selectedId])

  return (
    <>
      <div className="page w-full">
        <div className="p-4">
          <div className="mb-2 flex items-center justify-between">
            <h1>Live Feeds</h1>
            <div className="flex items-center gap-3">
              <a
                href={`${getBasePath()}${rawPath}`}
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center gap-1 text-sm whitespace-nowrap hover:underline">
                Raw feed <FiExternalLink />
              </a>
              <Button
                onClick={refresh}
                disabled={loading}
                icon={
                  <MdOutlineRefresh className={loading ? "animate-spin" : ""} />
                }>
                Refresh
              </Button>
            </div>
          </div>
          <div className="mt-2 flex items-center">
            <SearchBox
              value={query}
              onChange={setQuery}
              placeholder={`Search ${feedName.toLowerCase()}...`}
              className="shadow"
            />
            <span className="text-muted-ink ms-4 text-sm whitespace-nowrap">
              {`${items.length} ${itemLabel}${items.length === 1 ? "" : "s"}`}
            </span>
          </div>
          <TabNavigation tabs={feedTabs} />
        </div>

        <div className="h-full flex-1 overflow-auto p-4 pt-1">
          <Loader isLoading={loading} />
          {error && !loading && (
            <StateMessage
              variant="error"
              icon={FaMapMarkerAlt}
              title={`Could not load ${feedName}`}
              message={error.message}>
              <Button onClick={refresh} className="mt-4">
                Try again
              </Button>
            </StateMessage>
          )}
          {!error && !loading && filteredItems.length === 0 && (
            <StateMessage
              variant="empty"
              icon={query ? FaSearch : FaMapMarkerAlt}
              title={query ? "No matching feed items" : "No feed items"}
              message={
                query
                  ? "Try a different search."
                  : `The ${feedName} currently has no items.`
              }
            />
          )}
          <ul className="space-y-2">
            {!loading &&
              !error &&
              filteredItems.map((item) => {
                const selected = item.id === selectedId
                return (
                  <li
                    key={item.id}
                    ref={(element) => {
                      if (element) cardRefs.current.set(item.id, element)
                      else cardRefs.current.delete(item.id)
                    }}
                    className={
                      selected
                        ? "rounded-lg ring-2 ring-blue-500 ring-offset-2 dark:ring-offset-gray-900"
                        : ""
                    }>
                    <ExpandableCard
                      open={selected}
                      onToggle={(open) => toggleItem(item.id, open)}
                      summary={
                        <div className="flex flex-col justify-between">
                          <div className="flex flex-wrap items-center space-x-2">
                            <h4 className="capitalize">{item.title}</h4>
                            <div className="location-text flex items-center space-x-1 text-sm text-nowrap">
                              <FaMapMarkerAlt className="mb-0.5 text-sm" />
                              <p className="body2 mt-0.5">{item.subtitle}</p>
                            </div>
                          </div>
                          {item.summary}
                        </div>
                      }>
                      <div className="border-divider-color border-t pt-1">
                        {item.details}
                      </div>
                    </ExpandableCard>
                  </li>
                )
              })}
          </ul>
        </div>
      </div>
      <FeedMapLayers
        items={items}
        selectedId={selectedId}
        onSelect={selectItem}
        title={feedName}
      />
    </>
  )
}

export default FeedBrowser
