# DataHub application

This Spring Boot application implements the DataHub API, ingestion and event processing. See the [DataHub overview](../README.md) for the workflow, dependencies, configuration and deployment limitations.

## Local development

Install JDK 21 and Maven. From the repository root, install the shared Protobuf library with `mvn -f wz-datahub-schemas/pom.xml install`. Configure the environment variables used by [application.yaml](./src/main/resources/application.yaml), including reachable MongoDB, Kafka, Keycloak and GIS services, and disable or configure unused integrations. Then run from this directory:

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
.\mvnw.cmd spring-boot:run
```

On Unix-like systems use `./mvnw spring-boot:run`. The default port is 8081 and the default context path is `/datahub`. The `dev` profile does not substitute for the external services or environment configuration.

## Mobile API notes

`POST /auth/token` returns HTTP 401 when Keycloak returns HTTP 400 with `error=invalid_grant` and `error_description=Invalid user credentials`. Other Keycloak error statuses are preserved.

Set `MAPBOX_ACCESS_TOKEN` in the API environment. Authenticated users with the `ROLE_USER` Keycloak role can retrieve it with `GET /app/mapbox-token`; the response is plain text with `Cache-Control: no-store`. The endpoint returns HTTP 503 until configured. Use a public token with only required scopes and suitable URL restrictions; authorized mobile users can extract it. Paths above are relative to the configured context path.
