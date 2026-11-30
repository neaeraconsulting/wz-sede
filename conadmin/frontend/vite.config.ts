/// <reference types="vitest/config" />
import { defineConfig } from "vite"
import react from "@vitejs/plugin-react"
import tailwindcss from "@tailwindcss/vite"
import path from "path"

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  resolve: {
    alias: {
      "@client-api": path.resolve(__dirname, "../client-api/dist"),
      "@client-api/*": path.resolve(__dirname, "../client-api/dist/*"),
    },
  },
  build: {
    // for arcgis
    chunkSizeWarningLimit: 2600,
    // outDir: "../server/src/main/resources/static",
  },
  server: {
    proxy: {
      "/api": "http://localhost:8080",
      "/login": "http://localhost:8080",
      "/logout": "http://localhost:8080",
      "/oauth2": "http://localhost:8080",
      "/actuator": "http://localhost:8080",
    },
  },
  test: {
    globals: true,
    environment: "jsdom",
    setupFiles: ["./src/test/setup.ts"],
    coverage: {
      provider: "v8",
      reporter: ["text", "json", "html"],
      include: ["src/**/*.{ts,tsx}"],
      exclude: ["src/test/fixtures.ts", "**/*.d.ts"],
    },
  },
})
