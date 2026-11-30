import { StrictMode } from "react"
import { createRoot } from "react-dom/client"
import "./App.css"
import App from "./App"
import { ApiProvider } from "./providers/ApiProvider"
import { UserProvider } from "./providers/UserProvider"
createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <ApiProvider>
      <UserProvider>
        <App />
      </UserProvider>
    </ApiProvider>
  </StrictMode>
)
