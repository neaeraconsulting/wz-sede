# Client API Module Guide

This module provides a TypeScript client for the ConAdmin backend API, generated from the OpenAPI specification.

***Note:** Most of the interactions with this module should be handled through the react application.*

---

## Project Structure

```
client-api/
├─ src/                # Generated TypeScript client source
├─ dist/               # Compiled output (after build)
├─ typescript-fetch.config.json  # OpenAPI Generator configuration
```

---

## Prerequisites

* **Node.js**
* **npm**

*See the root [README.md](./README.md) for version info*

---

## Generating the OpenAPI Spec

Before generating the client, ensure the latest API contract is available:

```shell
./gradlew generateOpenApiDocs
```

This will produce [`APISpec.json`](../APISpec.json) in the project root

---

## Installation

From the project root, install dependencies:

```shell
npm install --prefix ./client-api
```

---

## Code Generation

Generate the TypeScript client under `client-api/src/`:

```shell
npm run oas-code-gen --prefix ./client-api
```

This script runs the generator, and builds out the module based on the open api script created from the spring boot application

[as defined in `package.json`](./package.json)

---

## Usage

1. Ensure `client-api/src/` is generated.

2. In your React app or other TypeScript project, import the client:

   ```ts
   import { ProjectsApi, Configuration } from 'client-api';

   const config = new Configuration({ basePath: '/example' });
   const api = new ProjectsApi(config);

   // e.g. fetch projects
   api.getProjects().then(response => { /* ... */ });
   ```

3. Keep the spec & client in sync: when the backend changes, re-run `gradle generateOpenApiDocs` and `npm run oas-code-gen`.

---

## Further Reading

* OpenAPI Generator configuration: [typescript-fetch.config.json](./typescript-fetch.config.json)
