# Work Zone Activity Monitor API

This project was generated using [spring initalizr](https://start.spring.io/#!type=maven-project&language=java&platformVersion=3.4.2&packaging=jar&jvmVersion=21&groupId=com.wzam&artifactId=work-zone-data-hub&name=work-zone-data-hub&description=Work%20Zone%20Activity%20Monitor&packageName=com.wydot.wz_datahub.api&dependencies=lombok,docker-compose,webflux,security,oauth2-client,oauth2-resource-server,postgresql,data-mongodb,kafka,prometheus,restdocs)

# Running Locally

```
$env:SPRING_PROFILES_ACTIVE="dev"
mvn spring-boot:run
```

## Token errors

`POST /auth/token` returns HTTP 401 when Keycloak returns HTTP 400 with
`error` set to `invalid_grant` and `error_description` set to
`Invalid user credentials`. Other Keycloak error statuses are preserved.

## Mapbox access token

Set `MAPBOX_ACCESS_TOKEN` in the API environment. Authenticated users with the
`ROLE_USER` Keycloak role can retrieve it with `GET /app/mapbox-token`; the
response body is the raw token as plain text and is marked
`Cache-Control: no-store`.
The endpoint returns HTTP 503 until the token is configured. Use a Mapbox
public token with only the required scopes and appropriate URL restrictions;
any authorized mobile user can read and extract this token.
