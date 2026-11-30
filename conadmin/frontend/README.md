# Frontend Guide

This document covers setup, development, testing, linting, and production builds for the ConAdmin React application.

---

## Prerequisites

* **Node.js**
* **npm**

*See the root [README.md](../README.md) for version info*

---

## Installation

From the project root, install node packages:

```shell
npm install --prefix ./frontend
```
*This will also install client-api module packages*

Build the client-api module

```shell 
npm run prebuild --prefix ./frontend
```

## Development

Start the React application in development mode with hot reload:

```shell
npm run dev --prefix ./frontend
```

This command will:

1. Build TypeScript project references (`tsc -b`).
2. Launch Vite dev server and open your browser.

### Browser TMC role override

For UI testing, the browser can override whether React presents the current user as a TMC user. This works in development and production builds and persists for the current browser and origin.

Run one of these commands in the browser developer console:

```js
// Show the TMC UI.
localStorage.setItem("conadmin.debug.tmcRole", "true"); location.reload()

// Show the non-TMC/read-only UI.
localStorage.setItem("conadmin.debug.tmcRole", "false"); location.reload()

// Remove the override and use the authenticated session role.
localStorage.removeItem("conadmin.debug.tmcRole"); location.reload()
```

This override changes frontend presentation only. It does not grant server permissions; protected requests still require the authenticated TMC role and may return `403 Forbidden`.

---

## Available Scripts

The following scripts are defined in [`frontend/package.json`](./package.json):

| Script          | Description                                         |
| --------------- | --------------------------------------------------- |
| `preinstall`    | Installs `frontend` and `client-api` deps           |
| `prebuild`      | Installs `client-api` deps and runs code generation |
| `dev`           | Start Vite dev server with TypeScript build         |
| `build`         | Create production build (`frontend/dist/`)          |
| `preview`       | Preview the production build locally                |
| `lint`          | Run ESLint (errors only, no warnings allowed)       |
| `test`          | Run Vitest tests                                    |
| `test:watch`    | Run tests in watch mode                             |
| `test:coverage` | Run tests with coverage report                      |
| `test:ui`       | Launch Vitest UI                                    |

---

## Testing & Coverage

Our front end uses **Vitest** and **React Testing Library**.

```bash
npm run test --prefix ./frontend
npm run test:watch --prefix ./frontend
npm run test:coverage --prefix ./frontend
```
***Note:** Ensure the `npm run lint` passes as this is a requirement to pass the ci/cd test pipeline.*

**Coverage Reports**:

* HTML report: [frontend/coverage/index.html](./coverage/index.html)
* JSON report: [frontend/coverage/coverage-final.json](./coverage/coverage-final.json)

---

## Production Build

Generate and preview the optimized production bundle:

```shell
npm install --prefix ./frontend
npm run build --prefix ./frontend
npm run preview --prefix ./frontend
```

The built assets will reside in `frontend/dist/`.

---

## Linting & Formatting

This project enforces code quality with ESLint, Prettier, and Tailwind CSS plugin:

```shell
npm run lint --prefix ./frontend
```

---

### Client-API Code Generation

Before building or running the frontend, the client-api needs to be generated.

```shell
npm run oas-code-gen --prefix ./client-api
```

> Note: The `prebuild` script in `frontend/package.json` installs client-api packages and generates the module automatically

---

## Further Reading

* Client-API module: see the client-api [README.md](../client-api/README.md) for details on API generation
* Root-level configuration: see `../.env` variables and overall project setup in the main `README.md`
