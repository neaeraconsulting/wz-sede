# Message generator application

This Java Spring Boot service generates and manages CWZ messages from road event updates. See the [message generator overview](../README.md) for the architecture, configuration, deployment prerequisites and current publishing scope.

## Local development

Install JDK 21 and Maven. From the repository root, install the shared schema library with `mvn -f wz-datahub-schemas/pom.xml install`. Configure the environment variables in [application.yaml](./src/main/resources/application.yaml), including reachable Kafka, MongoDB, Keycloak, DataHub and, when enabled, SDX. From this directory run:

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
.\mvnw.cmd spring-boot:run
```

On Unix-like systems use `./mvnw spring-boot:run`. The application listens on port 8082 with `/message-generator` as the default context path. The `dev` profile does not provide external services or credentials. Management endpoints include `actuator/health` and `actuator/scheduledtasks` under the context path, subject to the application's security configuration.
