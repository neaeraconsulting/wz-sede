# Work Zone Data Hub

The Work Zone Data Hub is part of Wyoming's Work Zone Statewide Enterprise Data Environment (WZ-SEDE), developed under the 2024–2026 USDOT SMART grant with WYDOT, Neaera Consulting, Trihydro, and ICF. It brings field observations and work zone management data together to help agencies keep work zone information current.

![Dataflow diagram](./dataflow.png)

## Operational workflow

1. The hub receives management-system events and field observations, including Work Zone Activity Monitor (WZAM) reports, drive recordings, mobile worker and vehicle locations, connected devices, and vehicle location data.
2. It converts source data into observations and evaluates them against existing events. A material change may result in a proposed update; the decision process is recorded for review. Not every observation produces an update.
3. ConAdmin users review proposed updates and manage the approved events. ConAdmin publishes event changes over Kafka for downstream consumers, including the [message generator](../wz-message-generator/README.md).

The broader Wyoming deployment distributes approved events as CWZ and TIM through SDX and ODE. Deployment integrations vary: the DataHub `/output/wzdx`, `/output/cwz`, `/output/tim`, and `/output/rsm` handlers currently return empty placeholder objects or lists. See the message generator documentation for its implemented publishing path.

## Event generation examples

These scenarios illustrate how observations can inform work zone updates. Actual results depend on configured sources, processing rules, roadway geometry, and the agency's approval workflow.

### Worker presence at a planned event

A planned event is created in the state reporting system. Workers at the site share their locations using WZAM. The DataHub associates those observations with the work zone and proposes a worker-presence update. Once reviewed and approved, the event can communicate that workers are present.

<img src="./docs/images/worker-presence.png" alt="Worker presence example" width="400">

### Connected field devices

An arrow board and start and end location markers can establish a work zone's location. The DataHub can propose a new event from these observations and evaluate updates when associated devices move or change status. Depending on configuration, an arrow board's display state can also indicate lane closures or worker presence. Location markers can identify the start, end, or center of an event.

<img src="./docs/images/field-devices.png" alt="Event generated from connected field devices" width="400">

### Mobile workers and vehicles

An active automatic vehicle location (AVL) feed or a WZAM mobile vehicle location can support an event around a slow-moving vehicle, such as a snowplow, mowing vehicle, or striping crew. A WZAM worker sharing their location can support a worker-presence zone around that person. Vehicle activity can be established by WZAM or by vehicle properties, depending on the integration.

<img src="./docs/images/mobile-vehicle.png" alt="Mobile vehicle event" width="400">

<img src="./docs/images/mobile-worker.png" alt="Mobile worker presence" width="400">

### Drive recording

A field user drives through a work zone while recording traffic impacts with voice commands in WZAM. The DataHub combines the recorded location and reported impacts to generate a proposed work zone map. This helps document complex work zones and their on-the-ground conditions for review.

<img src="./docs/images/drive-recording-map.png" alt="Drive recording work zone map" width="400">

<img src="./docs/images/drive-recording-app.png" alt="WZAM drive recording interface" width="400">

### Device active beyond a scheduled end

A planned event reaches its scheduled end while an associated connected arrow board remains active. After ingesting the device status, the DataHub can propose extending the event's end time so it continues to reflect field conditions. The agency's review and approval workflow determines when the update is applied.

## Wyoming deployment context

WZ-SEDE addresses work zone data quality and sharing across disconnected management systems. The project combined connected devices, WZAM field reporting, DataHub processing, and a centralized management system. WZAM supports form submissions, drive recordings, map viewing, and worker and vehicle location sharing; KML submissions are another source of event information.

Preliminary Wyoming results for a July?October review period reported an average of 866 updates per month (about 30 per day). Common sources included mobile workers and vehicles, management-system edits, and mobile app reports. The reported deployment included 426 AVL devices, 11 Ver-Mac devices, 12 WZAM users, and one iCone arrow board. These figures are preliminary and describe that review period, not current system usage.

## Components and dependencies

- `datahub/`: Java 21 Spring Boot application, mobile API, ingestion, update processing, and Kafka integration.
- `resources/`: Keycloak, Nginx, MongoDB index, and Kafka configuration; `sample_messages/` contains example source data.
- `jpo-utils/`: infrastructure tooling included as a Git submodule.
- [Shared schemas and topic documentation](../wz-datahub-schemas/README.md) describe the Protobuf interfaces.

The application requires reachable Kafka, MongoDB, Keycloak, and an ArcGIS-compatible roadway geometry service. Enabled source integrations require their endpoints and credentials. Nginx and its certificates are needed when using the supplied proxy. The supplied Compose file includes infrastructure from `jpo-utils`; choose profiles for the services appropriate to your deployment. The DataHub application listens on port 8081, with `/datahub` as its default context path.

## Setup

1. From the repository root, initialize the infrastructure submodules: `git submodule update --init --recursive`.
2. Copy `sample.env` in this directory to `.env` and replace the example credentials. Set `DOCKER_HOST_IP` to an address reachable from containers, configure Kafka, MongoDB, Keycloak and GIS, and disable or configure each device feed. Set `KEYCLOAK_ENDPOINT` to a complete URL including its scheme. For Nginx, configure the selected template and certificate files under `resources/nginx/ssl/`.
3. Review `COMPOSE_PROFILES` and the included `jpo-utils` configuration. The sample enables DataHub, Keycloak, Nginx, MongoDB, Kafka and Kafka Connect; `docker compose up --build -d` starts the selected profiles. Inspect `docker compose config` before starting and `docker compose ps` / `docker compose logs datahub` afterward. External systems and credentials are not supplied.

**Build limitation:** the application Dockerfile expects a complete `datahub/wz-datahub-schemas` Maven project inside its build context, but the tracked shared schema project is at `../wz-datahub-schemas`. Supply that project at the Dockerfile's expected path before building, or adapt the build context. The local Maven instructions below use the shared project directly.

Configuration names and defaults are defined by [Compose](./docker-compose.yml) and [application.yaml](./datahub/src/main/resources/application.yaml). In particular, the sample repeats `ICONE_INGEST_MAX_AGE` under Ver-Mac; set `VER_MAC_INGEST_MAX_AGE` explicitly. Notification variable names in the sample also differ from those passed by Compose: use the `SLACK_*_NOTIFICATION_*` names in Compose. Some application settings are not forwarded by Compose and must be added to the service environment if needed. Do not commit `.env` or credentials.

For a local Maven run and mobile API notes, see [datahub/README.md](./datahub/README.md).

## Integrating another region

Provide or connect an ArcGIS-compatible geometry service, then identify data sources, output consumers, and the event review/approval workflow. For each source, agree on its schema, protocol, update frequency, and push or pull mechanism; implement a receiver or retriever and map incoming records to internal observations. Configure an identity provider and user access, then validate the end-to-end workflow with representative data. Device and output availability depends on the adapters and services actually deployed.

## Presentation exports

- [Datahub Event Generation](./docs/Datahub%20Event%20Generation.pdf)
- [Work Zone Data Hub](./docs/Work%20Zone%20Data%20Hub.pdf)
