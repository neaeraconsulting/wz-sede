import { Routes, Route } from "react-router-dom"
import FieldDeviceList from "../field-devices/FieldDevicesList"
import { ProjectProvider } from "../../providers/ProjectProvider"

const FieldDevicePage = () => {
  return (
    <ProjectProvider>
      <Routes>
        <Route path="*" element={<FieldDeviceList />} />
      </Routes>
    </ProjectProvider>
  )
}

export default FieldDevicePage
