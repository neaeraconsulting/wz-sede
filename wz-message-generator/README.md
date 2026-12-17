# Work Zone Message Generator

The message generator is part of Wyoming's WZ-SEDE SMART grant project. It consumes ConAdmin road event changes from Kafka, translates events into Connected Work Zone (CWZ) messages, and manages those messages in the Situation Data Exchange (SDX). It uses DataHub for synchronization and data source metadata, and MongoDB to maintain links between road events and SDX identifiers.

```mermaid
flowchart LR
    ConAdmin -->|road event changes| Kafka
    Kafka --> Generator[Message generator]
    DataHub -->|event synchronization and metadata| Generator
    Generator <--> MongoDB
    Generator -->|CWZ create, update, delete| SDX
```

For the broader workflow, field inputs, and approval process, see the [DataHub documentation](../wz-datahub/README.md). The broader Wyoming deployment distributes approved events as TIM and CWZ through SDX and ODE. The active road-event handler in this repository invokes the CWZ generator; it does not establish a WZDx publishing pipeline or TIM/ODE integration. The DataHub output endpoints are currently placeholders.

## Operation

On creation the generator creates CWZ messages. On update it updates linked messages, or creates them if no links exist; on removal it deletes linked messages. MongoDB stores the road event-to-SDX identifier links used for this lifecycle. Cleanup is configurable. Administrators can request event synchronization from DataHub and inspect links through authenticated admin endpoints. See [AdminController](./message_generator/src/main/java/com/wydot/message_generator/controllers/AdminController.java) for paths and authorization; deletion endpoints affect SDX messages.

## Setup and configuration

Prerequisites are Java 21 for local builds, Docker Compose for container deployment, and reachable Kafka, MongoDB, Keycloak, DataHub and SDX services. SDX publishing requires an endpoint and access token. Initialize infrastructure with `git submodule update --init --recursive` from the repository root.

Copy `sample.env` to `.env` in this directory and configure the host addresses, `MONGO_URI`, Kafka broker, Keycloak URL (including scheme), `DATAHUB_API_ENDPOINT`, SDX endpoint and token. Review cleanup and `CWZ_*` options, including alternating events and road-event exclusions. Replace example credentials and publisher/contact metadata; never commit secrets. The default sample profile starts only `message_generator`; select additional infrastructure profiles only when needed. Run `docker compose config`, then `docker compose up --build -d`; use `docker compose ps` and `docker compose logs message_generator` to inspect startup. The container exposes application port 8082 as host port 8092; the default context path is `/message-generator`.

**Configuration caveat:** Compose passes the variables listed in [docker-compose.yml](./docker-compose.yml), not every variable in `sample.env` or [application.yaml](./message_generator/src/main/resources/application.yaml). In particular, `SDX_INTEGRATION_ENABLED`, `CWZ_PUBLISHER`, `CWZ_CONTACT_*`, and `WYDOT_DATA_SOURCE_*` are not forwarded to the container. Add them to the Compose service environment when overriding application defaults. The `WZDX_*` variables currently passed by Compose are not the CWZ metadata settings read by the application.

**Build limitation:** the Dockerfile expects a complete `message_generator/wz-datahub-schemas` Maven project inside its build context, whereas the tracked schema project is at `../wz-datahub-schemas`. Supply it at the expected path before building, or adapt the build context. See [local development](./message_generator/README.md) for a Maven build using the shared project.
