# WYDOT ConAdmin #

The WYDOT ConAdmin application supports management of standard and Smart Work Zone construction projects.

## Prerequisites

Here is what you will need to install before setting up the ConAdmin application:

- **Java 21+**: The server is built with Java 21. Install from [Eclipse Temurin](https://adoptium.net/).
- **Node.js 24+**: Required for the client side React application. Download from [Node.js website](https://nodejs.org/).
    - Alternatively, use [nvm](https://github.com/nvm-sh/nvm) (Node Version Manager) to install and manage Node versions. Run `nvm use` from the project root to automatically switch to the correct version, and use `nvm install` to install the proper version if you don't have it already. 
- **Docker & Docker Compose**: Required for local development and containerized deployments.
    - Install [Docker Desktop](https://www.docker.com/products/docker-desktop/)
    - Or [Docker Engine](https://docs.docker.com/engine/install/) + [Docker Compose](https://docs.docker.com/compose/install/)

**Verify Installations**:

- Java: `java -version` (should show version 21 or higher)
- Node.js: `node -v` (should show v24.x or higher)
  - nvm (optional): `nvm current`
- Docker: `docker --version` and `docker-compose --version`

## How do I get set up?

The majority of the project is maintained through scripts and sane default values. There is a need to create an `.env` file from the `sample.env` when running the application locally
or in a new environment. Running the following command will walk you through the process of generating a new `.env` file.

**NOTE:** If you are running locally, you can find the defaults in [application.yaml](server/src/main/resources/application.yaml).
For example, `${POSTGRES_HOST:postgres}` means the default value is `postgres` (which is only used if `POSTGRES_HOST` is not set in your .env)

```shell
sh generate_env.sh
```

If you want to back up your `.env` file before updating it, run the following command:

```shell
cp .env .env.backup
```

This copies your existing `.env` file into `.env.backup`.
The [.gitignore](.gitignore) file ignores files like `.env` and `.env.*` explicitly, so follow that naming pattern if you want to have multiple `.env` files like `.env.test` or `.env.prod`.

### Protocol Buffer schemas

ConAdmin uses the shared Protocol Buffer sources, including `wzdx.proto`, in
[`../wz-datahub-schemas`](../wz-datahub-schemas/README.md). In the WZ-SEDE repository,
`conadmin/` and `wz-datahub-schemas/` are sibling directories. From `conadmin/`, install
the generated library before building the server:

```shell
mvn -f ../wz-datahub-schemas/pom.xml clean install
```

## Configuration

See [CONFIG](CONFIG.md) for application configuration, including frontend GIS service URLs.
GIS lookups are disabled by default. Configure optional services in `frontend/.env.local` before building.

## Deployment instructions

### Local

Note: If you recently pulled new changes from the remote, you should [initialize the database](#database-setup) and regenerate your `.env` with `sh generate_env.sh`

To deploy the application _locally_, run the following command:

```shell
./gradlew bootRun
```

If you do not want/need to build the React app, you can skip that step with:

```shell
./gradlew bootRun -x npmBuild
```

**Note:** by default, Live Reloading is enabled for the Spring Boot application. If you want to redeploy code changes, you can make
edits to the relevant java files and trigger a build via your IDE or by running `./gradlew build` in a new terminal. Spring Boot will
automatically swap trigger LiveReload of the modified files without restarting the entire application.

The local PostgreSQL container automatically installs the schema snapshot and imports
[`seed-data.sql`](seed-data.sql) when its data volume is first initialized. Generated ID sequences
are advanced past the fixture IDs so newly created records do not collide with demo records.
Restarting or recreating the container with the same volume preserves edits and does not reseed it.

Existing initialized volumes are left unchanged. To import the demo data into an existing local
database manually, run:

```shell
cat seed-data.sql | docker exec -i postgres psql -v ON_ERROR_STOP=1 -U postgres -d conadmin
cat server/docker/postgres/sync-sequences.sql | docker exec -i postgres psql -v ON_ERROR_STOP=1 -U postgres -d conadmin
```

To stop the application _locally_ press CTRL+C (Windows) or Command (⌘) + C (Mac)

A Kafka Admin UI is available locally while the application is running with the docker compose profile `debug`.
You can manually start it from Docker Desktop or your docker UI client of choice, too. When it is running, you can view it at http://localhost:8001/ui/
It is disabled by default to support faster local startup times, as the UI takes 30 seconds to a minute to start up.

You can view the Swagger UI for the API at http://localhost:8080/swagger-ui.html

A local Keycloak realm and confidential `conadmin` client start with the other Docker Compose
services. Open ConAdmin at http://localhost:8080 and sign in with either demo account:

```text
Viewer: viewer / viewer
Editor: editor / editor
```

The Keycloak administration console is available at http://localhost:8081 with the separate
local admin account `admin / admin`. These credentials are development examples. The local
Spring profile uses the checked-in local issuer, client credentials, and generic `editor` role.
The realm import is applied when the Keycloak container starts against its empty internal store;
recreate that container to load changes to the demo realm. PostgreSQL data is stored separately.

Non-local profiles read `OIDC_ISSUER_URI`, `OIDC_CLIENT_ID`, and `OIDC_CLIENT_SECRET` from the environment.

### Production / Development

To build the application for production/development, run:

```shell
./gradlew extractDockerImage
```

This will build a docker image with everything needed to run the application and store it in your local repository. 
Note: The build excludes external dependencies like Postgres.

The test coverage information is available at [index.html](./server/build/reports/jacoco/test/html/index.html)
after the build completes. You can also generate the coverage without building the image by running `./gradlew test`.

### Deploying

The image built by `extractDockerImage` is a standard OCI image. Run it with the environment variables
described in [CONFIG](CONFIG.md) and a reachable PostgreSQL/PostGIS database and Kafka broker. Deployment
automation for specific environments is maintained outside this repository.

Once running, the actuator endpoints report build info and connection health:

- `/actuator/info`: build name, version and build time (editor sign-in required)
- `/actuator/health`: public overall status; component details require editor sign-in
- `/actuator/prometheus`: metrics (editor sign-in required)

### TIM publishing

TIM publishing is an optional extension point through `TimPublisher`. The public application
includes a no-op provider and makes no outbound TIM requests. Supply a provider implementation
separately and set `TIM_PUBLISHING_ENABLED=true` to enable publishing after committed road-event
changes. The provider owns message mapping, identifiers, transport, and delivery configuration.

## Database setup

Fresh installations use a single Flyway migration:
[`V1__schema_snapshot.sql`](server/src/main/resources/db/migration/V1__schema_snapshot.sql).
It creates the current application schema, indexes, constraints, sequences, and built-in contact
types. PostgreSQL must have PostGIS available; the migration enables the extension in `public`.
The database user must be allowed to create the extension, or an administrator can enable it first.

The snapshot contains no operational data, old data-conversion steps, legacy integration triggers,
or previous Flyway history. The local development container imports demonstration data separately
from `seed-data.sql` on first initialization.

The local Spring profile runs Flyway at startup. To initialize an empty database using Gradle,
configure its connection in the root `.env` file, start PostgreSQL, and run:

```shell
./gradlew :server:flywayMigrate
./gradlew :server:flywayValidate
./gradlew :server:flywayInfo
```

For a database initialized by Flyway, the schema version should be `1`, with one successful
`schema snapshot` migration. The local Docker container instead installs the snapshot during
initialization, and the local Spring profile records a Flyway baseline at version `1` on first
startup. Automatic baselining remains disabled outside the local profile.

This snapshot is for new databases;
it does not upgrade databases created with the removed migration chain. Existing installations
need a separately planned data migration into a fresh database. Future changes can start at
`V2__description.sql`; leave the released snapshot unchanged.

### Open Api Spec

#### Client API Module

The client api module acts as the api communication handler between our React app and the ConAdmin api. All request and response type information along with functions to use the api are included in
this module and should be used for all communication with the backend api.

Changes to the api for the spring boot application require the `generateOpenApiDocs` task to run while the application is active to update the Open Api Spec.

```shell
./gradlew bootRun 
```
Then in a separate shell instance run 
```shell
./gradlew generateOpenApiDocs 
```

See the Client API Module [README.md](./client-api/README.md) for more info.

### Notifications

The application provides a generic `NotificationService` extension point. The default
implementation skips delivery and does not create notification history records. Supply a
provider implementation separately to enable task notifications.

The notification schema in this public snapshot uses the generic `TASK` target.
Use a fresh database for this snapshot; see [Database setup](#database-setup) for existing-installation guidance.

## Troubleshooting

### Common Issues

- **Database Connection Issues**: Ensure PostgreSQL is running and your `.env` file has the correct connection details.
- **Port Conflicts**: If port 8080 or 5173 are already in use, modify the port settings in your `.env` file.
- **Container Issues**: Run `docker ps` to check container status. Use `docker logs conadmin-app --follow` to see application logs.


### Reference Documentation

For further reference, please consider the following sections:

* [Official Gradle documentation](https://docs.gradle.org)
* [Spring Boot Gradle Plugin Reference Guide](https://docs.spring.io/spring-boot/3.4.4/gradle-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/3.4.4/gradle-plugin/packaging-oci-image.html)
* [Spring Configuration Processor](https://docs.spring.io/spring-boot/3.4.4/specification/configuration-metadata/annotation-processor.html)
* [Spring Boot DevTools](https://docs.spring.io/spring-boot/3.4.4/reference/using/devtools.html)
* [Docker Compose Support](https://docs.spring.io/spring-boot/3.4.4/reference/features/dev-services.html#features.dev-services.docker-compose)
* [Flyway Migration](https://docs.spring.io/spring-boot/3.4.4/how-to/data-initialization.html#howto.data-initialization.migration-tool.flyway)
* [MapStruct documentation](https://mapstruct.org/documentation/stable/reference/html/)
