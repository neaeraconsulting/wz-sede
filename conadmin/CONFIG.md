# Application Configuration

This application uses Spring Boot's configuration system. The following properties have default values
that can be overridden with environment variables.

## Environment Variables

The following environment variables can be configured in your `.env` file:

| Environment Variable    | Description                                                                 | Example Value                           |
|-------------------------|-----------------------------------------------------------------------------|-----------------------------------------|
| POSTGRES_HOST           | PostgreSQL database host (optionally `host:port`)                           | localhost:5432                          |
| POSTGRES_DB_NAME        | PostgreSQL database name                                                    | conadmin                                |
| POSTGRES_USERNAME       | PostgreSQL database username                                                | postgres                                |
| POSTGRES_PASSWORD       | PostgreSQL database password                                                | postgres                                |
| POSTGRES_SSL_ROOT_CERT  | Path to the CA certificate used to verify the database server (`verify-full`) | /etc/ssl/certs/postgres_ca.crt        |
| SERVER_PORT             | Application server port                                                     | 8080                                    |
| CONADMIN_URL            | ConAdmin application URL                                                    | https://conadmin.example.org            |
| OIDC_ISSUER_URI         | OIDC issuer used for discovery                                              | http://localhost:8081/realms/conadmin   |
| OIDC_CLIENT_ID          | Confidential OIDC client ID                                                 | conadmin                                |
| OIDC_CLIENT_SECRET      | Confidential OIDC client secret                                             | (provided by your identity provider)    |
| SESSION_COOKIE_SECURE   | Send the session cookie only over HTTPS                                     | true                                    |
| CONADMIN_EDITOR_ROLES   | Comma-separated OIDC realm roles allowed to edit; defaults to editor, must not be empty | editor                             |

OIDC sign-in uses Spring Security's Authorization Code flow. The provider must allow the callback
`{application-base-url}/login/oauth2/code/oidc`. Keep `OIDC_CLIENT_SECRET` only in the server's
environment; it is never a frontend setting. `SESSION_COOKIE_SECURE` is overridden to `false` by the
local Spring profile so local HTTP development continues to work.

`CONADMIN_EDITOR_ROLES` controls who may make changes. A user whose `realm_access.roles` claim contains
any listed role (case-insensitive) is granted ConAdmin's `EDITOR` role, which the API and the UI both use. Only the listed
roles grant editing access. The default is `editor`; an explicitly empty value prevents startup.
Changes apply after restart and take effect at each user's next sign-in. The local profile fixes
this mapping to `editor` to match its bundled demo realm; other profiles use `CONADMIN_EDITOR_ROLES`.

The local realm contains only two demo application users: `editor` and `viewer`. The viewer has
no editor role. The Keycloak administrator is a separate local administration account and is not
an application user. All checked-in credentials are local-development examples.

## TIM publishing

`TIM_PUBLISHING_ENABLED` defaults to `false`. To enable delivery, supply a `TimPublisher` bean
and set this flag to `true`. Without a provider, the default implementation skips publishing and
cleanup without making outbound requests. The read-only profile disables publishing.

The provider receives road-event data, an optional project key, and work-zone type after commit.
Cleanup receives application sub-event IDs and the captured work-zone type. Provider-specific
payloads, identifier conventions, filtering, endpoint URLs, credentials, and TLS settings belong
in the separately supplied implementation. DataHub integration is independent of this extension.

## Understanding Spring Boot's Configuration Hierarchy

Spring Boot loads configuration from multiple sources in a specific order of precedence:
1. Command-line arguments
2. SPRING_APPLICATION_JSON environment property
3. **Environment variables**
4. Application properties (application.yml, application.properties)

When the same property is defined in multiple places, the value from the source with higher precedence is used. This means your environment variables will automatically override the YAML defaults.

## Frontend GIS services

GIS services are optional. With no URLs configured, route searches return no candidates and
measure lookups return no geometry; the application can run without GIS services.

Copy `frontend/sample.env` to `frontend/.env.local` and configure these before building:

| Variable | Description | Default |
|----------|-------------|---------|
| VITE_GIS_ROUTE_LAYER_URL | Complete URL of an ArcGIS-compatible route feature layer | Disabled |
| VITE_GIS_MEASURE_TO_GEOMETRY_URL | Complete URL of an ArcGIS-compatible measure-to-geometry operation | Disabled |
| VITE_GIS_ROUTE_FIELDS | JSON object mapping application field names to service field names | Generic names below |

URLs may be absolute (with appropriate CORS support) or same-origin proxy paths. The application
uses the configured measure endpoint directly and passes route IDs unchanged. Layer selection,
identifier conversion, and service-specific fallback behavior belong in a separately supplied adapter.

Route field mappings default to `objectId`, `routeId`, `fullName`, `startMilepost`, and `endMilepost`.
Optional `cityCounty` and `roadwayNameType` fields are requested only when mapped. For example,
`VITE_GIS_ROUTE_FIELDS={"fullName":"display_name"}` changes only the name field. Mapping values
must be simple field identifiers containing letters, digits, and underscores, starting with a letter
or underscore. The search service must support the mapped fields, SQL-style filtering, and polyline
features. Measure lookup uses ArcGIS `locations`, `outSR`, and `f` request parameters and expects
geometry paths in the response's `locations` array.

Vite embeds these values in the browser bundle at build time. They are public settings and must
never contain credentials. Rebuild the frontend after changing them. Root server `.env` settings
are separate from `frontend/.env.local`.

## Management endpoints

Only `health`, `info`, and `prometheus` are exposed over HTTP. Health status is public for readiness
checks; component details require a signed-in user with the `EDITOR` role. The management index,
info, metrics, and any additional management endpoints require the same role. Other Actuator
endpoints remain unexposed unless explicitly enabled in deployment configuration. Configuration
property values remain hidden in the local profile.
