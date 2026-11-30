# Wyoming's Work Zone Statewide Enterprise Data Environment (WZ-SEDE)

This repository contains the projects and tools that make up Wyoming's Work Zone Statewide Enterprise Data Environment (WZ-SEDE), part of a 2024 USDOT Smart Grant. This includes projects for collecting, managing, and publishing smart work zone data: a field reporting mobile app, a data hub that aggregates and normalizes work zone information, construction administrator management and review software, shared Protobuf schemas, and a message generator that publishes standardized WZDx and CWZ messages.

![Dataflow Diagram](./docs/dataflows_all.png)

## Prerequisites

Each project's README has its own run instructions. Between them, you will need:

| Dependency                | Version                                             | Needed by                                                                                                                       |
| ------------------------- | --------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------- |
| Git                       | any recent                                          | all                                                                                                                             |
| Docker and Docker Compose | recent                                              | wz-datahub, wz-message-generator, conadmin (Kafka, MongoDB, PostgreSQL/PostGIS, Keycloak, Mailpit, and the services themselves) |
| JDK                       | 21                                                  | wz-datahub, conadmin (server), wz-message-generator, wz-datahub-schemas                                                         |
| Apache Maven              | 3.9+ (`mvnw` wrapper included in message_generator) | Java Maven projects, wz-datahub-schemas (including installing it for conadmin)                                                  |
| Gradle                    | wrapper included (`gradlew`); no separate install   | conadmin (server build and frontend bundling)                                                                                   |
| Flutter SDK               | 3.24.5+ (managed via [fvm](https://fvm.app/))       | wz-activity-monitor                                                                                                             |
| Dart SDK                  | bundled with Flutter                                | wz-activity-monitor (`build_runner`)                                                                                            |
| Node.js                   | 24+                                                 | conadmin (frontend and client-api)                                                                                              |
| `protoc`                  | 3.25.x recommended                                  | wz-activity-monitor (Dart protobuf generation); Maven downloads its own for Java                                                |

Runtime infrastructure, normally started through the docker compose files:

- **Kafka** for road event and device messaging
- **MongoDB** for DataHub and message generator state
- **PostgreSQL** for reports, recordings, and projects; ConAdmin uses its own PostgreSQL database with the PostGIS extension
- **Keycloak** for authentication (ConAdmin works with any OIDC provider; its local compose file includes a demo Keycloak realm)
- **Mailpit** for capturing ConAdmin notification emails during local development
- **External access (not included):** an SDX API account for publishing WZDx/CWZ messages, and TMC data sources, which are WYDOT systems you must provide or mock. ConAdmin can optionally use ArcGIS-compatible GIS route services, which are also not included

Configuration: copy each project's `sample.env` to `.env` and fill in values (ConAdmin includes `generate_env.sh` to prompt for them). The `wz-datahub-schemas` project is a sibling folder; the Dockerfiles build it automatically, and for local Maven builds run `mvn install` in it first.

## Projects

| Project                                        | Description                                                                                                                                                                        | Stack                                                                 |
| ---------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------- |
| [conadmin](./conadmin)                         | Construction administration web app for managing projects, road events, and field devices, reviewing DataHub update requests, and publishing project feeds                         | Java Spring Boot, React / TypeScript, PostgreSQL/PostGIS, Kafka, OIDC |
| [wz-activity-monitor](./wz-activity-monitor)   | Mobile/web app for field personnel to report work zone activities and record work zones                                                                                            | Flutter / Dart                                                        |
| [wz-datahub](./wz-datahub)                     | Aggregates data from TMC data centers, field devices, construction vehicles, and the activity monitor; produces CWZ and WZDx messages and the data needed for TIM and RSM messages | Java Spring Boot, Keycloak, PostgreSQL, MongoDB, Kafka                |
| [wz-datahub-schemas](./wz-datahub-schemas)     | Protobuf definitions shared between the DataHub, ConAdmin, and clients                                                                                                             | Protobuf, Maven                                                       |
| [wz-message-generator](./wz-message-generator) | Translates road events into WZDx and CWZ messages and deposits them to the SDX                                                                                                     | Java Spring Boot, Kafka, MongoDB                                      |

## Architecture

### System context

```mermaid
flowchart LR
    Field["Field personnel"] --> App["Activity Monitor app"]
    Devices["Field devices<br/>(arrow boards, etc.)"] --> DataHub
    Vehicles["Construction vehicles"] --> DataHub
    TMC["TMC data centers"] --> DataHub
    App -->|"reports and recordings"| API["DataHub API (FastAPI)"]
    API --> PG[(PostgreSQL)]
    API --> DataHub["DataHub (Spring Boot)"]
    Staff["TMC staff"] --> ConAdmin["ConAdmin"]
    ConAdmin <-->|"Protobuf over Kafka"| DataHub
    ConAdmin --> CAPG[(ConAdmin PostgreSQL/PostGIS)]
    ConAdmin -->|"sign-in"| OIDC["OIDC provider (Keycloak)"]
    ConAdmin -.->|"optional route lookups"| GIS["GIS route services"]
    DataHub <--> Mongo[(MongoDB)]
    DataHub -->|"road events and data source metadata"| MsgGen["Message Generator"]
    MsgGen -->|"WZDx and CWZ"| SDX["SDX API"]
    DataHub -.->|"TIM / RSM inputs"| RSU["RSU / TIM / RSM generation"]
```

### Message generation flow

```mermaid
flowchart
    subgraph Internal["WYDOT On-Premise Systems"]
        ConAdmin[ConAdmin]
        Kafka[(Kafka)]
        MessageGenerator[Message Generator]
        DataHub[DataHub]
        MongoDB[(MongoDB)]
    end

    SDX[SDX API]

    ConAdmin -->|"publish road event updates"| Kafka
    Kafka -->|"consumes road events"| MessageGenerator
    MessageGenerator -->|"deposit and manage WZDx and CWZ"| SDX
    MessageGenerator <-->|"store cosmos_ids"| MongoDB
    DataHub -->|"retrieve road events and data source metadata"| MessageGenerator
    DataHub <-->|"store road events and data source metadata"| MongoDB
```

### Deployed services (DataHub docker compose)

```mermaid
flowchart LR
    App["Activity Monitor"] --> Nginx["wzam_nginx"]
    Nginx --> API["wzam_api"]
    API --> KC["wzam_keycloak"]
    API --> PG[(wzam_postgres)]
    KC --> PG
    DH["datahub"] --> Mongo[(MongoDB)]
    DH --> Kafka[(Kafka)]
```

### ConAdmin and DataHub Kafka topics

ConAdmin and the DataHub exchange Protobuf messages over Kafka. Topic names and schemas are listed in [wz-datahub-schemas/kafka_topics.md](./wz-datahub-schemas/kafka_topics.md).

```mermaid
flowchart LR
    ConAdmin["ConAdmin"]
    DataHub["DataHub"]

    ConAdmin -->|"topic.conadmin.project"| DataHub
    ConAdmin -->|"topic.conadmin.field_device"| DataHub
    ConAdmin -->|"topic.conadmin.road_event_update"| DataHub
    ConAdmin -->|"topic.conadmin.road_event_approval"| DataHub
    DataHub -->|"topic.datahub.work_zone<br/>(requested road event updates)"| ConAdmin
    DataHub -->|"topic.datahub.field_device<br/>(device updates)"| ConAdmin
```

### ConAdmin services (local docker compose)

```mermaid
flowchart LR
    Browser["Browser (React app)"] --> App["ConAdmin server<br/>(Spring Boot, :8080)"]
    App --> PG[(postgres<br/>PostgreSQL/PostGIS)]
    App -->|"OIDC sign-in"| KC["keycloak<br/>(demo realm, :8081)"]
    App <--> Kafka[(kafka)]
    App -->|"notification email"| Mail["mailpit"]
    KUI["kafka-ui<br/>(debug profile, :8001)"] -.-> Kafka
    Browser -.->|"optional"| GIS["GIS route services<br/>(not included)"]
```

### Schema relationships

The Protobuf models in `wz-datahub-schemas` are consumed by the Java projects (generated by Maven) and by the Flutter app (generated with `protoc`).

```mermaid
flowchart TD
    Project --> RoadEvent
    RoadEvent --> RoadSubEvent
    FieldDevice --> RoadSubEvent
    Common["common.proto<br/>(timestamps, geometry)"] --> Project & RoadEvent & RoadSubEvent & FieldDevice
    WZDx["wzdx.proto<br/>(WZDx enums/messages)"] --> RoadEvent & RoadSubEvent
    ConAdminMsg["conadmin.proto<br/>(ConAdmin to DataHub)"] --> RoadEvent
    DataHubMsg["datahub.proto<br/>(DataHub to ConAdmin)"] --> RoadEvent
```

---

## conadmin

Web application for WYDOT construction and TMC staff to manage standard and smart work zone construction projects. ConAdmin is the system of record for projects and their road events; it publishes changes to the DataHub and reviews update requests coming back from the field.

- **Projects**: project details, contacts, contractors, milestones, and districts
- **Road events and road sub events**: work zone locations by route and milepost, lane status, speed reductions, worker presence, delays, and recurring schedules
- **Pending road events**: review, approve, or reject road event updates requested through the DataHub
- **Field devices**: assign connected devices (arrow boards, message signs, and others) to projects and road events, and view their status
- **Feeds**: construction project and live map feeds of current road events
- **Notifications**: email reminders for upcoming project milestones

Sub-projects:

- `server`: Spring Boot API, Kafka producers and consumers, Flyway schema, and email templates
- `frontend`: React / TypeScript web app, bundled into the server build
- `client-api`: TypeScript API client generated from the server's OpenAPI spec (`APISpec.json`)

Services in its docker compose file (`conadmin/server/docker-compose.yml`), started automatically by the local Spring profile:

- postgres: PostgreSQL/PostGIS, initialized with the schema snapshot and demo data from `seed-data.sql`
- kafka: Kafka broker for exchanging messages with the DataHub
- keycloak: demo OIDC realm with local `editor` and `viewer` accounts
- mailpit: captures outgoing email for local testing
- kafka-ui: optional Kafka admin UI (`debug` profile)

TIM publishing, task notifications, and GIS service adapters are extension points; the public code includes no-op defaults, and deployers supply their own implementations.

Run instructions: see [conadmin/README.md](./conadmin/README.md). Configuration: see [conadmin/CONFIG.md](./conadmin/CONFIG.md).

---

## wz-activity-monitor

Allows authenticated personnel to report work zone activities from the field:

- **Reports**: ongoing one-off work, e.g. lighting repair
  - _static_: non-moving events
  - _mobile_: dynamic events, tied to a license plate or on-device location syncing
- **Recordings**: mapping a work zone road section or activity area by driving through and recording signage and worker presence
- Uploading and downloading reports and recordings

Built off the [Work Zone Data Collection Tool](https://github.com/TonyEnglish/Work_Zone_Data_Collection_Toolset).

Setup, Flutter version management, protobuf generation, and build runner steps: see [wz-activity-monitor/README.md](./wz-activity-monitor/README.md).

---

## wz-datahub

Uses live data from TMC data centers, deployed field devices, active construction vehicles, and Activity Monitor submissions to keep work zone data real-time and accurate, then generates standardized outputs: CWZ and WZDx messages, plus the information required to generate TIM and RSM messages.

Sub-projects:

- `datahub`: receives external data, processes requested updates, and generates output messages (Java Spring Boot)
- `jpo-utils`: utility scripts for managing MongoDB and other infrastructure components
- `resources`: Keycloak and Postgres configuration scripts
- `sample_messages`: directory containing sample message files for testing and reference

Services in its docker compose file:

- datahub: DataHub application, which handles receiving external data, processing requested updates, and generating output messages
- wzam_keycloak: Keycloak image which handles api and reporting app authentication
- wzam_postgres: PostgreSQL server which stores project, road segment, activity area, reports, and recordings
- mongo_full: MongoDB server for storing work zone data
- kafka_full: Kafka broker for message streaming
- kafka_connect: Kafka Connect for integrating Kafka with other systems

Run instructions: see [wz-datahub/README.md](./wz-datahub/README.md) and [wz-datahub/datahub/README.md](./wz-datahub/datahub/README.md).

---

## wz-datahub-schemas

Protobuf schema definitions for DataHub messages:

1. `common.proto`: generic types, including timestamps and geometry
2. `conadmin.proto`: messages from the ConAdmin to the DataHub, keeping the DataHub in sync with ConAdmin changes
3. `datahub.proto`: messages from the DataHub to the ConAdmin, including requested updates and newly registered devices
4. `field_device.proto`: `FieldDevice`, a connected work zone device (like an arrow board) sharing location and other properties
5. `project.proto`: `Project`, a construction project/funding source
6. `road_event.proto`: `RoadEvent`, metadata and location of an entire work zone, linking to multiple road sub events
7. `road_sub_event.proto`: `RoadSubEvent`, a small portion of a work zone with static properties (speed limit, worker presence, lane status)
8. `wzdx.proto`: WZDx message objects and enums used by other messages

Imports use downloaded copies of [google/type](https://github.com/googleapis/googleapis/tree/master/google/type) and [google/protobuf](https://github.com/protocolbuffers/protobuf/tree/main/src/google/protobuf) protos.

Build and library usage: see [wz-datahub-schemas/README.md](./wz-datahub-schemas/README.md).

---

## wz-message-generator

WZDx and CWZ message generators and translators for smart work zone applications (see the architecture diagrams above). It consumes road events from Kafka, retrieves road events and data source metadata from the DataHub, and deposits and manages WZDx/CWZ messages in the SDX. Supporting directories include `jpo-utils/` (Kafka, MongoDB, and Kafka Connect docker setups), `resources/` (Kafka and Keycloak config), `sample_messages/`, and an API collection under `SWZ Message Generator/`.

Run instructions: see [wz-message-generator/README.md](./wz-message-generator/README.md) and [wz-message-generator/message_generator/README.md](./wz-message-generator/message_generator/README.md).

---

## Security note

Never commit `.env` files or credentials. Only the `sample.env` templates are intended to be tracked.
