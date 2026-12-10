import { Navigate, Route, Routes } from "react-router-dom"
import ConstructionFeed from "../feeds/ConstructionFeed"
import LiveMapFeed from "../feeds/LiveMapFeed"

const FeedPage = () => (
  <Routes>
    <Route index element={<Navigate to="live-map" replace />} />
    <Route path="live-map" element={<LiveMapFeed />} />
    <Route path="construction" element={<ConstructionFeed />} />
    <Route path="*" element={<Navigate to="/feeds/live-map" replace />} />
  </Routes>
)

export default FeedPage
