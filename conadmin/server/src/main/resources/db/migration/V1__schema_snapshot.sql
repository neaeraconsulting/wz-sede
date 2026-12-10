-- Current application schema for fresh installations.
-- Requires PostgreSQL with PostGIS available. Contains no operational data or prior migration history.

CREATE EXTENSION IF NOT EXISTS postgis WITH SCHEMA public;

-- conadmin; Type: SCHEMA; Schema: -

CREATE SCHEMA IF NOT EXISTS conadmin;

-- device_status; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.device_status AS ENUM (
    'UNKNOWN',
    'OK',
    'WARNING',
    'ERROR',
    'OFFLINE',
    'INACTIVE'
);

-- device_type; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.device_type AS ENUM (
    'UNKNOWN',
    'ARROW_BOARD',
    'CAMERA',
    'DYNAMIC_MESSAGE_SIGN',
    'FLASHING_BEACON',
    'HYBRID_SIGN',
    'LOCATION_MARKER',
    'TRAFFIC_SENSOR',
    'TRAFFIC_SIGNAL',
    'MOBILE_VEHICLE',
    'FIELD_WORKER'
);

-- lane_status; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.lane_status AS ENUM (
    'LANE_STATUS_UNKNOWN',
    'LANE_STATUS_OPEN',
    'LANE_STATUS_CLOSED',
    'LANE_STATUS_SHIFT_LEFT',
    'LANE_STATUS_SHIFT_RIGHT',
    'LANE_STATUS_MERGE_LEFT',
    'LANE_STATUS_MERGE_RIGHT',
    'LANE_STATUS_ALTERNATING_FLOW'
);

-- lane_type; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.lane_type AS ENUM (
    'LANE_TYPE_UNKNOWN',
    'LANE_TYPE_GENERAL',
    'LANE_TYPE_EXIT_LANE',
    'LANE_TYPE_EXIT_RAMP',
    'LANE_TYPE_ENTRANCE_LANE',
    'LANE_TYPE_ENTRANCE_RAMP',
    'LANE_TYPE_SIDEWALK',
    'LANE_TYPE_BIKE_LANE',
    'LANE_TYPE_SHOULDER',
    'LANE_TYPE_PARKING',
    'LANE_TYPE_MEDIAN',
    'LANE_TYPE_TWO_WAY_CENTER_TURN_LANE'
);

-- layer_type; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.layer_type AS ENUM (
    'BASE',
    'SPEED_REDUCTION',
    'WORKER_PRESENCE'
);

-- marked_location_type; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.marked_location_type AS ENUM (
    'UNKNOWN',
    'GENERIC',
    'FLAGGER',
    'LANE_CLOSURE_START',
    'LANE_CLOSURE_END',
    'WORKER_PRESENCE_START',
    'WORKER_PRESENCE_END',
    'WORKER_POSITION',
    'ROAD_CLOSURE_START',
    'ROAD_CLOSURE_END',
    'ROAD_EVENT_START',
    'ROAD_EVENT_END',
    'SPEED_REDUCTION_START',
    'SPEED_REDUCTION_END',
    'INCIDENT_START',
    'INCIDENT_END',
    'APPROACH_REGION'
);

-- notification_record_type; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.notification_record_type AS ENUM (
    'PROJECT',
    'ROAD_EVENT',
    'DEVICE'
);

-- notification_target; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.notification_target AS ENUM (
    'EMAIL',
    'TASK'
);

-- notification_type; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.notification_type AS ENUM (
    'PROJECT_START_MILESTONE',
    'PROJECT_END_MILESTONE',
    'NEW_PENDING_ROAD_EVENT',
    'NEW_UNASSIGNED_DEVICE',
    'UNASSIGNED_DEVICES_DIGEST'
);

-- pending_road_event_status; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.pending_road_event_status AS ENUM (
    'ACCEPTED',
    'REJECTED',
    'SUBMITTED'
);

-- road_event_status; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.road_event_status AS ENUM (
    'ACTIVE',
    'INACTIVE',
    'UNKNOWN'
);

-- road_surface_type; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.road_surface_type AS ENUM (
    'UNKNOWN',
    'PAVED',
    'GRAVEL',
    'DIRT',
    'GROOVED'
);

-- update_source; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.update_source AS ENUM (
    'DATAHUB',
    'TMC_OPERATOR'
);

-- update_source_type; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.update_source_type AS ENUM (
    'REPORT_SUMMARY',
    'RECORDING_SUMMARY',
    'FIELD_DEVICE_SUMMARIES'
);

-- vehicle_impact; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.vehicle_impact AS ENUM (
    'VEHICLE_IMPACT_UNKNOWN',
    'VEHICLE_IMPACT_ALL_LANES_CLOSED',
    'VEHICLE_IMPACT_SOME_LANES_CLOSED',
    'VEHICLE_IMPACT_ALL_LANES_OPEN',
    'VEHICLE_IMPACT_ALTERNATING_ONE_WAY',
    'VEHICLE_IMPACT_SOME_LANES_CLOSED_MERGE_LEFT',
    'VEHICLE_IMPACT_SOME_LANES_CLOSED_MERGE_RIGHT',
    'VEHICLE_IMPACT_ALL_LANES_OPEN_SHIFT_LEFT',
    'VEHICLE_IMPACT_ALL_LANES_OPEN_SHIFT_RIGHT',
    'VEHICLE_IMPACT_SOME_LANES_CLOSED_SPLIT',
    'VEHICLE_IMPACT_FLAGGING',
    'VEHICLE_IMPACT_TEMPORARY_TRAFFIC_SIGNAL'
);

-- work_type; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.work_type AS ENUM (
    'UNKNOWN',
    'MAINTENANCE',
    'MINOR_ROAD_DEFECT_REPAIR',
    'ROADSIDE_WORK',
    'OVERHEAD_WORK',
    'BELOW_ROAD_WORK',
    'BARRIER_WORK',
    'SURFACE_WORK',
    'PAINTING',
    'ROADWAY_RELOCATION',
    'ROADWAY_CREATION'
);

-- work_zone_type; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.work_zone_type AS ENUM (
    'STATIC',
    'MOVING',
    'PLANNED_MOVING_AREA',
    'UNKNOWN'
);

-- worker_presence; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.worker_presence AS ENUM (
    'UNKNOWN',
    'IN_WORK_ZONE_WORKING',
    'IN_WORK_ZONE_NOT_WORKING',
    'MOBILE_EQUIPMENT_IN_WORK_ZONE_MOVING',
    'MOBILE_EQUIPMENT_IN_WORK_ZONE_NOT_MOVING',
    'FIXED_EQUIPMENT_IN_WORK_ZONE',
    'HUMANS_BEHIND_BARRIER',
    'HUMANS_IN_RIGHT_OF_WAY',
    'WORKERS_IN_WORK_ZONE_WORKING',
    'WORKERS_IN_WORK_ZONE_NOT_WORKING'
);

-- worker_presence_confidence; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.worker_presence_confidence AS ENUM (
    'UNKNOWN',
    'LOW',
    'MEDIUM',
    'HIGH'
);

-- worker_presence_method; Type: TYPE; Schema: conadmin

CREATE TYPE conadmin.worker_presence_method AS ENUM (
    'UNKNOWN',
    'CAMERA_MONITORING',
    'CONES_PRESENT',
    'MAINTENANCE_VEHICLE_PRESENT',
    'WEARABLES_PRESENT',
    'MOBILE_DEVICE_PRESENT',
    'CHECK_IN_APP',
    'CHECK_IN_VERBAL',
    'SCHEDULED'
);

-- base_layer; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.base_layer (
    id bigint NOT NULL,
    road_sub_event_id bigint NOT NULL,
    vehicle_impact conadmin.vehicle_impact NOT NULL,
    road_surface_type conadmin.road_surface_type DEFAULT 'UNKNOWN'::conadmin.road_surface_type NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- base_layer_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.base_layer_aud (
    rev integer NOT NULL,
    revtype smallint,
    id bigint NOT NULL,
    vehicle_impact character varying(255),
    road_surface_type character varying(255)
);

-- base_layer_id_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.base_layer ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME conadmin.base_layer_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- contact_choices_v2; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.contact_choices_v2 (
    key bigint NOT NULL,
    active boolean DEFAULT true NOT NULL,
    last_name text,
    first_name text,
    phone text,
    email text,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- contact_choices_v2_key_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.contact_choices_v2 ALTER COLUMN key ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME conadmin.contact_choices_v2_key_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- contact_type; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.contact_type (
    id integer NOT NULL,
    code character(1) NOT NULL,
    name character varying(120) NOT NULL
);

-- contact_type_id_seq; Type: SEQUENCE; Schema: conadmin

CREATE SEQUENCE conadmin.contact_type_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- contact_type_id_seq; Type: SEQUENCE OWNED BY; Schema: conadmin

ALTER SEQUENCE conadmin.contact_type_id_seq OWNED BY conadmin.contact_type.id;

-- contractor_choices_v2; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.contractor_choices_v2 (
    key bigint NOT NULL,
    active boolean DEFAULT true NOT NULL,
    name text,
    addr1 text,
    addr2 text,
    city text,
    state text,
    zip text,
    phone text
);

-- contractor_choices_v2_key_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.contractor_choices_v2 ALTER COLUMN key ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME conadmin.contractor_choices_v2_key_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- delay_choices_v2; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.delay_choices_v2 (
    code numeric(5,0) NOT NULL,
    enabled boolean,
    sort_order numeric(5,0),
    short_desc character varying(20),
    description character varying(100),
    copy_date timestamp without time zone
);

-- event_recurrences; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.event_recurrences (
    id bigint NOT NULL,
    start_time time without time zone,
    end_time time without time zone,
    start_date date,
    end_date date,
    monday boolean DEFAULT false NOT NULL,
    tuesday boolean DEFAULT false NOT NULL,
    wednesday boolean DEFAULT false NOT NULL,
    thursday boolean DEFAULT false NOT NULL,
    friday boolean DEFAULT false NOT NULL,
    saturday boolean DEFAULT false NOT NULL,
    sunday boolean DEFAULT false NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- event_recurrences_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.event_recurrences_aud (
    rev integer NOT NULL,
    revtype smallint,
    id bigint NOT NULL,
    start_time time without time zone,
    end_time time without time zone,
    start_date date,
    end_date date,
    monday boolean,
    tuesday boolean,
    wednesday boolean,
    thursday boolean,
    friday boolean,
    saturday boolean,
    sunday boolean,
    created_at timestamp without time zone,
    last_updated_at timestamp without time zone
);

-- event_recurrences_id_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.event_recurrences ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME conadmin.event_recurrences_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- field_device_audits; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.field_device_audits (
    id bigint NOT NULL,
    device_id text NOT NULL,
    message_id text NOT NULL,
    update_timestamp timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    update_type character varying(20) NOT NULL,
    update_source conadmin.update_source NOT NULL,
    CONSTRAINT field_device_audits_update_type_check CHECK (((update_type)::text = ANY ((ARRAY['CREATE'::character varying, 'UPDATE'::character varying, 'DELETE'::character varying])::text[])))
);

-- field_device_audits_id_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.field_device_audits ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME conadmin.field_device_audits_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- field_device_its_inventory_ids; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.field_device_its_inventory_ids (
    field_device_id text NOT NULL,
    its_inventory_device_id bigint NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- field_device_road_event_assignments; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.field_device_road_event_assignments (
    id bigint NOT NULL,
    road_event_id bigint NOT NULL,
    field_device_id text NOT NULL,
    assignment_date timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_updated timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- field_device_road_event_assignments_id_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.field_device_road_event_assignments ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME conadmin.field_device_road_event_assignments_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- field_devices; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.field_devices (
    id text NOT NULL,
    geojson public.geometry(Point,4326) NOT NULL,
    serial_number text NOT NULL,
    make text NOT NULL,
    model text NOT NULL,
    name text NOT NULL,
    status conadmin.device_status DEFAULT 'UNKNOWN'::conadmin.device_status NOT NULL,
    type conadmin.device_type DEFAULT 'UNKNOWN'::conadmin.device_type NOT NULL,
    firmware_version text,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- ipd_project; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.ipd_project (
    key integer NOT NULL,
    project_num character varying(32),
    project_name character varying(80),
    contractor_name character varying(40),
    re_name character varying(40),
    re_lead character varying(9),
    re_city character varying(20),
    re_phone character varying(15),
    eng_est_amt numeric(12,2),
    est_compl_dat timestamp with time zone,
    orig_cntrct_amt numeric(12,2),
    tot_cntrct_amt numeric(12,2),
    p_description character varying(80),
    p_detailed_description character varying(4000)
);

-- ipd_project_key_seq; Type: SEQUENCE; Schema: conadmin

CREATE SEQUENCE conadmin.ipd_project_key_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- ipd_project_key_seq1; Type: SEQUENCE; Schema: conadmin

CREATE SEQUENCE conadmin.ipd_project_key_seq1
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- ipd_project_key_seq1; Type: SEQUENCE OWNED BY; Schema: conadmin

ALTER SEQUENCE conadmin.ipd_project_key_seq1 OWNED BY conadmin.ipd_project.key;

-- kafka_msg_id_seq; Type: SEQUENCE; Schema: conadmin

CREATE SEQUENCE conadmin.kafka_msg_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- lanes; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.lanes (
    id bigint NOT NULL,
    lane_type conadmin.lane_type NOT NULL,
    lane_status conadmin.lane_status NOT NULL,
    base_layer_id bigint NOT NULL
);

-- lanes_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.lanes_aud (
    id bigint NOT NULL,
    rev bigint NOT NULL,
    revtype smallint NOT NULL,
    lane_status character varying(255),
    lane_type character varying(255)
);

-- lanes_id_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.lanes ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME conadmin.lanes_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- my_sequence; Type: SEQUENCE; Schema: conadmin

CREATE SEQUENCE conadmin.my_sequence
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- notification_history; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.notification_history (
    id bigint NOT NULL,
    notification_type conadmin.notification_type NOT NULL,
    record_type conadmin.notification_record_type,
    record_id character varying(36),
    target conadmin.notification_target NOT NULL,
    destination text NOT NULL,
    created_at timestamp with time zone NOT NULL,
    successful boolean NOT NULL,
    error_message text
);

-- notification_history_id_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.notification_history ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME conadmin.notification_history_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- pending_road_event_history; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.pending_road_event_history (
    id bigint NOT NULL,
    pending_road_event_id bigint NOT NULL,
    related_road_event_id bigint,
    action conadmin.pending_road_event_status NOT NULL,
    action_timestamp timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- pending_road_event_history_id_seq; Type: SEQUENCE; Schema: conadmin

CREATE SEQUENCE conadmin.pending_road_event_history_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- pending_road_event_history_id_seq; Type: SEQUENCE OWNED BY; Schema: conadmin

ALTER SEQUENCE conadmin.pending_road_event_history_id_seq OWNED BY conadmin.pending_road_event_history.id;

-- pending_road_events; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.pending_road_events (
    id bigint NOT NULL,
    external_id bigint NOT NULL,
    request_id bigint NOT NULL,
    protobuf_data bytea NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- pending_road_events_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.pending_road_events_aud (
    rev integer NOT NULL,
    revtype smallint,
    id bigint NOT NULL,
    external_id bigint,
    request_id bigint,
    protobuf_data bytea
);

-- pending_road_events_id_seq; Type: SEQUENCE; Schema: conadmin

CREATE SEQUENCE conadmin.pending_road_events_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- pending_road_events_id_seq; Type: SEQUENCE OWNED BY; Schema: conadmin

ALTER SEQUENCE conadmin.pending_road_events_id_seq OWNED BY conadmin.pending_road_events.id;

-- project_contacts; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.project_contacts (
    id integer NOT NULL,
    project_id integer NOT NULL,
    contact_id integer NOT NULL,
    contact_type_id integer NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- project_contacts_id_seq; Type: SEQUENCE; Schema: conadmin

CREATE SEQUENCE conadmin.project_contacts_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- project_contacts_id_seq; Type: SEQUENCE OWNED BY; Schema: conadmin

ALTER SEQUENCE conadmin.project_contacts_id_seq OWNED BY conadmin.project_contacts.id;

-- projects_v2; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.projects_v2 (
    key numeric(18,0) NOT NULL,
    project_number character varying(50) NOT NULL,
    name character varying(100) NOT NULL,
    description character varying(1000),
    hyperlink character varying(300),
    status character(1) NOT NULL,
    last_updated timestamp without time zone,
    start_date character(8),
    completion_date character(8),
    contractor_fk bigint,
    tmc_notes character varying(1000),
    districts character varying(5) NOT NULL,
    created_at timestamp without time zone
);

-- projects_v2_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.projects_v2_aud (
    rev integer NOT NULL,
    revtype smallint,
    key bigint NOT NULL,
    project_number character varying(50),
    name character varying(100),
    description character varying(1000),
    hyperlink character varying(300),
    status character varying(255),
    created_at timestamp without time zone,
    last_updated timestamp without time zone,
    start_date character varying(8),
    completion_date character varying(8),
    contractor_fk integer,
    tmc_notes character varying(1000),
    districts character varying(5)
);

-- revchanges; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.revchanges (
    rev integer NOT NULL,
    entityname character varying(255) NOT NULL
);

-- revinfo; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.revinfo (
    rev integer NOT NULL,
    revtstmp bigint
);

-- revinfo_seq; Type: SEQUENCE; Schema: conadmin

CREATE SEQUENCE conadmin.revinfo_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- road_event_external_id_seq; Type: SEQUENCE; Schema: conadmin

CREATE SEQUENCE conadmin.road_event_external_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    MAXVALUE 449919
    CACHE 1
    CYCLE;

-- road_event_update_sources; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.road_event_update_sources (
    id bigint NOT NULL,
    road_event_id bigint NOT NULL,
    request_id bigint,
    source_type conadmin.update_source_type NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- road_event_update_sources_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.road_event_update_sources_aud (
    rev integer NOT NULL,
    revtype smallint,
    id bigint NOT NULL,
    road_event_id bigint,
    request_id bigint,
    source_type character varying(255),
    created_at timestamp without time zone
);

-- road_event_update_sources_id_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.road_event_update_sources ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME conadmin.road_event_update_sources_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- road_event_work_types; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.road_event_work_types (
    road_event_id bigint NOT NULL,
    is_architectural_change boolean DEFAULT false NOT NULL,
    code conadmin.work_type DEFAULT 'UNKNOWN'::conadmin.work_type NOT NULL
);

-- road_event_work_types_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.road_event_work_types_aud (
    rev integer NOT NULL,
    revtype smallint,
    is_architectural_change boolean,
    road_event_id bigint NOT NULL,
    code character varying(255) NOT NULL
);

-- road_events; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.road_events (
    id bigint NOT NULL,
    external_id bigint NOT NULL,
    name text NOT NULL,
    description text,
    status conadmin.road_event_status DEFAULT 'ACTIVE'::conadmin.road_event_status NOT NULL,
    start_date timestamp without time zone,
    end_date timestamp without time zone,
    work_zone_type conadmin.work_zone_type DEFAULT 'UNKNOWN'::conadmin.work_zone_type NOT NULL,
    geojson public.geometry(Geometry,4326),
    bbox public.geometry(Polygon,4326),
    recurrence_id bigint,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    project_key bigint,
    center_point public.geometry(Point,4326)
);

-- road_events_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.road_events_aud (
    rev integer NOT NULL,
    revtype smallint,
    id bigint NOT NULL,
    external_id bigint,
    name text,
    description text,
    start_date timestamp without time zone,
    end_date timestamp without time zone,
    status character varying(255),
    work_zone_type character varying(255),
    geojson public.geometry(Geometry,4326),
    bbox public.geometry(Polygon,4326),
    recurrence_id bigint,
    center_point public.geometry(Point,4326)
);

-- road_events_have_towns; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.road_events_have_towns (
    road_event_id bigint NOT NULL,
    town_key bigint NOT NULL
);

-- road_events_have_towns_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.road_events_have_towns_aud (
    rev integer NOT NULL,
    revtype smallint,
    road_event_id bigint NOT NULL,
    town_key bigint NOT NULL
);

-- road_events_id_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.road_events ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME conadmin.road_events_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- road_sub_event_external_id_seq; Type: SEQUENCE; Schema: conadmin

CREATE SEQUENCE conadmin.road_sub_event_external_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    MAXVALUE 449919
    CACHE 1
    CYCLE;

-- road_sub_event_v2_common_route_names; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.road_sub_event_v2_common_route_names (
    road_sub_event_id bigint NOT NULL,
    common_name character varying(255) NOT NULL
);

-- road_sub_events_v2; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.road_sub_events_v2 (
    key bigint NOT NULL,
    event_type character(1),
    route character varying(8),
    from_rm numeric(5,2) NOT NULL,
    to_rm numeric(5,2) NOT NULL,
    longitude numeric(9,6),
    latitude numeric(8,6),
    disabled boolean,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    disabled_at timestamp without time zone,
    geojson public.geometry(Geometry,4326),
    cardinal_direction character(1),
    start_longitude numeric(10,6),
    start_latitude numeric(10,6),
    end_longitude numeric(10,6),
    end_latitude numeric(10,6),
    external_id bigint,
    recurrence_id bigint,
    road_event_id bigint,
    layer_type conadmin.layer_type,
    start_location_type conadmin.marked_location_type DEFAULT 'UNKNOWN'::conadmin.marked_location_type NOT NULL,
    end_location_type conadmin.marked_location_type DEFAULT 'UNKNOWN'::conadmin.marked_location_type NOT NULL,
    delay_code integer
);

-- road_sub_events_v2_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.road_sub_events_v2_aud (
    key bigint NOT NULL,
    rev bigint NOT NULL,
    revtype smallint NOT NULL,
    external_id bigint,
    event_type character varying(255),
    event_id bigint,
    route character varying(8),
    from_rm numeric(6,3),
    to_rm numeric(6,3),
    surface character varying(255),
    disabled boolean,
    geojson public.geometry(Geometry,4326),
    cardinal_direction character varying(255),
    start_longitude numeric(10,6),
    start_latitude numeric(10,6),
    end_longitude numeric(10,6),
    end_latitude numeric(10,6),
    project_key bigint,
    recurrence_id bigint,
    layer_type character varying(255),
    start_location_type character varying(255),
    end_location_type character varying(255),
    latitude numeric,
    longitude numeric,
    delay_code numeric(5,0)
);

-- road_sub_events_v2_key_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.road_sub_events_v2 ALTER COLUMN key ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME conadmin.road_sub_events_v2_key_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- speed_reduction_layer; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.speed_reduction_layer (
    id bigint NOT NULL,
    road_sub_event_id bigint NOT NULL,
    reduced_speed_limit_mph integer,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- speed_reduction_layer_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.speed_reduction_layer_aud (
    rev integer NOT NULL,
    revtype smallint,
    id bigint NOT NULL,
    reduced_speed_limit_mph integer
);

-- speed_reduction_layer_id_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.speed_reduction_layer ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME conadmin.speed_reduction_layer_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- town_choices; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.town_choices (
    key bigint NOT NULL,
    name text
);

-- update_source_field_device_summaries; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.update_source_field_device_summaries (
    id bigint NOT NULL,
    update_source_id bigint NOT NULL,
    external_device_id bigint CONSTRAINT update_source_field_device_summarie_external_device_id_not_null NOT NULL,
    field_device_id character varying(255),
    update_date timestamp without time zone
);

-- update_source_field_device_summaries_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.update_source_field_device_summaries_aud (
    rev integer NOT NULL,
    revtype smallint,
    id bigint NOT NULL,
    update_source_id bigint,
    external_device_id bigint,
    field_device_id character varying(255),
    update_date timestamp without time zone
);

-- update_source_field_device_summaries_id_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.update_source_field_device_summaries ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME conadmin.update_source_field_device_summaries_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- update_source_recording_summaries; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.update_source_recording_summaries (
    id bigint NOT NULL,
    update_source_id bigint NOT NULL,
    external_recording_id bigint CONSTRAINT update_source_recording_summarie_external_recording_id_not_null NOT NULL,
    name character varying(255) NOT NULL,
    description text,
    "timestamp" timestamp without time zone,
    length_meters double precision,
    position_accuracy_meters double precision,
    contact_first_name character varying(255),
    contact_last_name character varying(255),
    contact_email character varying(255),
    contact_phone_country_code integer,
    contact_phone_area_code integer,
    contact_phone_number character varying(50)
);

-- update_source_recording_summaries_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.update_source_recording_summaries_aud (
    rev integer NOT NULL,
    revtype smallint,
    id bigint NOT NULL,
    update_source_id bigint,
    external_recording_id bigint,
    name character varying(255),
    description text,
    "timestamp" timestamp without time zone,
    length_meters double precision,
    position_accuracy_meters double precision,
    contact_first_name character varying(255),
    contact_last_name character varying(255),
    contact_email character varying(255),
    contact_phone_country_code integer,
    contact_phone_area_code integer,
    contact_phone_number character varying(255)
);

-- update_source_recording_summaries_id_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.update_source_recording_summaries ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME conadmin.update_source_recording_summaries_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- update_source_report_summaries; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.update_source_report_summaries (
    id bigint NOT NULL,
    update_source_id bigint NOT NULL,
    external_report_id bigint NOT NULL,
    name character varying(255) NOT NULL,
    description text,
    "timestamp" timestamp without time zone,
    contact_first_name character varying(255),
    contact_last_name character varying(255),
    contact_email character varying(255),
    contact_phone_country_code integer,
    contact_phone_area_code integer,
    contact_phone_number character varying(50)
);

-- update_source_report_summaries_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.update_source_report_summaries_aud (
    rev integer NOT NULL,
    revtype smallint,
    id bigint NOT NULL,
    update_source_id bigint,
    external_report_id bigint,
    name character varying(255),
    description text,
    "timestamp" timestamp without time zone,
    contact_first_name character varying(255),
    contact_last_name character varying(255),
    contact_email character varying(255),
    contact_phone_country_code integer,
    contact_phone_area_code integer,
    contact_phone_number character varying(255)
);

-- update_source_report_summaries_id_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.update_source_report_summaries ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME conadmin.update_source_report_summaries_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- worker_presence_layer; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.worker_presence_layer (
    id bigint NOT NULL,
    road_sub_event_id bigint NOT NULL,
    are_workers_present boolean DEFAULT false NOT NULL,
    worker_presence_definition conadmin.worker_presence,
    worker_presence_method conadmin.worker_presence_method,
    worker_presence_confidence conadmin.worker_presence_confidence,
    last_confirmed_date timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- worker_presence_layer_aud; Type: TABLE; Schema: conadmin

CREATE TABLE conadmin.worker_presence_layer_aud (
    rev integer NOT NULL,
    revtype smallint,
    id bigint NOT NULL,
    are_workers_present boolean,
    worker_presence_definition character varying(255),
    worker_presence_method character varying(255),
    worker_presence_confidence character varying(255)
);

-- worker_presence_layer_id_seq; Type: SEQUENCE; Schema: conadmin

ALTER TABLE conadmin.worker_presence_layer ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME conadmin.worker_presence_layer_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

-- contact_type id; Type: DEFAULT; Schema: conadmin

ALTER TABLE ONLY conadmin.contact_type ALTER COLUMN id SET DEFAULT nextval('conadmin.contact_type_id_seq'::regclass);

-- ipd_project key; Type: DEFAULT; Schema: conadmin

ALTER TABLE ONLY conadmin.ipd_project ALTER COLUMN key SET DEFAULT nextval('conadmin.ipd_project_key_seq1'::regclass);

-- pending_road_event_history id; Type: DEFAULT; Schema: conadmin

ALTER TABLE ONLY conadmin.pending_road_event_history ALTER COLUMN id SET DEFAULT nextval('conadmin.pending_road_event_history_id_seq'::regclass);

-- pending_road_events id; Type: DEFAULT; Schema: conadmin

ALTER TABLE ONLY conadmin.pending_road_events ALTER COLUMN id SET DEFAULT nextval('conadmin.pending_road_events_id_seq'::regclass);

-- project_contacts id; Type: DEFAULT; Schema: conadmin

ALTER TABLE ONLY conadmin.project_contacts ALTER COLUMN id SET DEFAULT nextval('conadmin.project_contacts_id_seq'::regclass);

-- base_layer base_layer_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.base_layer
    ADD CONSTRAINT base_layer_pkey PRIMARY KEY (id);

-- contact_choices_v2 contact_choices_v2_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.contact_choices_v2
    ADD CONSTRAINT contact_choices_v2_pkey PRIMARY KEY (key);

-- contact_type contact_type_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.contact_type
    ADD CONSTRAINT contact_type_pkey PRIMARY KEY (id);

-- contractor_choices_v2 contractor_choices_v2_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.contractor_choices_v2
    ADD CONSTRAINT contractor_choices_v2_pkey PRIMARY KEY (key);

-- delay_choices_v2 delay_choices_v2_pk; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.delay_choices_v2
    ADD CONSTRAINT delay_choices_v2_pk PRIMARY KEY (code);

-- ipd_project ipd_project_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.ipd_project
    ADD CONSTRAINT ipd_project_pkey PRIMARY KEY (key);

-- lanes_aud lanes_aud_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.lanes_aud
    ADD CONSTRAINT lanes_aud_pkey PRIMARY KEY (id, rev);

-- pending_road_event_history pending_road_event_history_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.pending_road_event_history
    ADD CONSTRAINT pending_road_event_history_pkey PRIMARY KEY (id);

-- pending_road_events pending_road_events_external_id_request_id_key; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.pending_road_events
    ADD CONSTRAINT pending_road_events_external_id_request_id_key UNIQUE (external_id, request_id);

-- pending_road_events pending_road_events_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.pending_road_events
    ADD CONSTRAINT pending_road_events_pkey PRIMARY KEY (id);

-- base_layer_aud pk_base_layer_aud; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.base_layer_aud
    ADD CONSTRAINT pk_base_layer_aud PRIMARY KEY (rev, id);

-- field_devices pk_device; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.field_devices
    ADD CONSTRAINT pk_device PRIMARY KEY (id);

-- event_recurrences pk_event_recurrences; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.event_recurrences
    ADD CONSTRAINT pk_event_recurrences PRIMARY KEY (id);

-- event_recurrences_aud pk_event_recurrences_aud; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.event_recurrences_aud
    ADD CONSTRAINT pk_event_recurrences_aud PRIMARY KEY (rev, id);

-- field_device_its_inventory_ids pk_field_device_its_inventory; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.field_device_its_inventory_ids
    ADD CONSTRAINT pk_field_device_its_inventory PRIMARY KEY (field_device_id);

-- lanes pk_lanes; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.lanes
    ADD CONSTRAINT pk_lanes PRIMARY KEY (id);

-- notification_history pk_notification_history; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.notification_history
    ADD CONSTRAINT pk_notification_history PRIMARY KEY (id);

-- pending_road_events_aud pk_pending_road_events_aud; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.pending_road_events_aud
    ADD CONSTRAINT pk_pending_road_events_aud PRIMARY KEY (rev, id);

-- projects_v2_aud pk_projects_v2_aud; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.projects_v2_aud
    ADD CONSTRAINT pk_projects_v2_aud PRIMARY KEY (rev, key);

-- revchanges pk_revchanges; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.revchanges
    ADD CONSTRAINT pk_revchanges PRIMARY KEY (rev, entityname);

-- revinfo pk_revinfo; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.revinfo
    ADD CONSTRAINT pk_revinfo PRIMARY KEY (rev);

-- road_events pk_road_event; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_events
    ADD CONSTRAINT pk_road_event PRIMARY KEY (id);

-- field_device_road_event_assignments pk_road_event_device_assignment; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.field_device_road_event_assignments
    ADD CONSTRAINT pk_road_event_device_assignment PRIMARY KEY (id);

-- road_event_update_sources pk_road_event_update_sources; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_event_update_sources
    ADD CONSTRAINT pk_road_event_update_sources PRIMARY KEY (id);

-- road_event_update_sources_aud pk_road_event_update_sources_aud; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_event_update_sources_aud
    ADD CONSTRAINT pk_road_event_update_sources_aud PRIMARY KEY (rev, id);

-- road_event_work_types pk_road_event_work_types; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_event_work_types
    ADD CONSTRAINT pk_road_event_work_types PRIMARY KEY (road_event_id, code);

-- road_event_work_types_aud pk_road_event_work_types_aud; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_event_work_types_aud
    ADD CONSTRAINT pk_road_event_work_types_aud PRIMARY KEY (rev, road_event_id, code);

-- road_events_aud pk_road_events_aud; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_events_aud
    ADD CONSTRAINT pk_road_events_aud PRIMARY KEY (rev, id);

-- road_events_have_towns pk_road_events_have_towns; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_events_have_towns
    ADD CONSTRAINT pk_road_events_have_towns PRIMARY KEY (road_event_id, town_key);

-- road_events_have_towns_aud pk_road_events_have_towns_aud; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_events_have_towns_aud
    ADD CONSTRAINT pk_road_events_have_towns_aud PRIMARY KEY (rev, road_event_id, town_key);

-- speed_reduction_layer_aud pk_speed_reduction_layer_aud; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.speed_reduction_layer_aud
    ADD CONSTRAINT pk_speed_reduction_layer_aud PRIMARY KEY (rev, id);

-- update_source_field_device_summaries pk_update_source_field_device_summaries; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.update_source_field_device_summaries
    ADD CONSTRAINT pk_update_source_field_device_summaries PRIMARY KEY (id);

-- update_source_field_device_summaries_aud pk_update_source_field_device_summaries_aud; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.update_source_field_device_summaries_aud
    ADD CONSTRAINT pk_update_source_field_device_summaries_aud PRIMARY KEY (rev, id);

-- update_source_recording_summaries pk_update_source_recording_summaries; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.update_source_recording_summaries
    ADD CONSTRAINT pk_update_source_recording_summaries PRIMARY KEY (id);

-- update_source_recording_summaries_aud pk_update_source_recording_summaries_aud; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.update_source_recording_summaries_aud
    ADD CONSTRAINT pk_update_source_recording_summaries_aud PRIMARY KEY (rev, id);

-- update_source_report_summaries pk_update_source_report_summaries; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.update_source_report_summaries
    ADD CONSTRAINT pk_update_source_report_summaries PRIMARY KEY (id);

-- update_source_report_summaries_aud pk_update_source_report_summaries_aud; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.update_source_report_summaries_aud
    ADD CONSTRAINT pk_update_source_report_summaries_aud PRIMARY KEY (rev, id);

-- worker_presence_layer_aud pk_worker_presence_layer_aud; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.worker_presence_layer_aud
    ADD CONSTRAINT pk_worker_presence_layer_aud PRIMARY KEY (rev, id);

-- project_contacts project_contacts_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.project_contacts
    ADD CONSTRAINT project_contacts_pkey PRIMARY KEY (id);

-- projects_v2 projects_v2_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.projects_v2
    ADD CONSTRAINT projects_v2_pkey PRIMARY KEY (key);

-- road_sub_event_v2_common_route_names road_sub_event_v2_common_rout_road_sub_event_id_common_name_key; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_sub_event_v2_common_route_names
    ADD CONSTRAINT road_sub_event_v2_common_rout_road_sub_event_id_common_name_key UNIQUE (road_sub_event_id, common_name);

-- road_sub_event_v2_common_route_names road_sub_event_v2_common_route_names_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_sub_event_v2_common_route_names
    ADD CONSTRAINT road_sub_event_v2_common_route_names_pkey PRIMARY KEY (road_sub_event_id, common_name);

-- road_sub_events_v2_aud road_sub_events_v2_aud_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_sub_events_v2_aud
    ADD CONSTRAINT road_sub_events_v2_aud_pkey PRIMARY KEY (key, rev);

-- road_sub_events_v2 road_sub_events_v2_external_id_key; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_sub_events_v2
    ADD CONSTRAINT road_sub_events_v2_external_id_key UNIQUE (external_id);

-- road_sub_events_v2 road_sub_events_v2_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_sub_events_v2
    ADD CONSTRAINT road_sub_events_v2_pkey PRIMARY KEY (key);

-- speed_reduction_layer speed_reduction_layer_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.speed_reduction_layer
    ADD CONSTRAINT speed_reduction_layer_pkey PRIMARY KEY (id);

-- town_choices town_choices_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.town_choices
    ADD CONSTRAINT town_choices_pkey PRIMARY KEY (key);

-- road_events uk_external_id; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_events
    ADD CONSTRAINT uk_external_id UNIQUE (external_id);

-- field_device_its_inventory_ids uk_inventory_id; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.field_device_its_inventory_ids
    ADD CONSTRAINT uk_inventory_id UNIQUE (its_inventory_device_id);

-- field_device_audits uk_message_id; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.field_device_audits
    ADD CONSTRAINT uk_message_id UNIQUE (message_id);

-- road_events uk_project_key; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_events
    ADD CONSTRAINT uk_project_key UNIQUE (project_key);

-- field_device_road_event_assignments uk_road_event_device_assignment; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.field_device_road_event_assignments
    ADD CONSTRAINT uk_road_event_device_assignment UNIQUE (road_event_id, field_device_id);

-- base_layer uq_base_layer_road_sub_event_id; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.base_layer
    ADD CONSTRAINT uq_base_layer_road_sub_event_id UNIQUE (road_sub_event_id);

-- speed_reduction_layer uq_speed_reduction_layer_road_sub_event_id; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.speed_reduction_layer
    ADD CONSTRAINT uq_speed_reduction_layer_road_sub_event_id UNIQUE (road_sub_event_id);

-- worker_presence_layer uq_worker_presence_layer_road_sub_event_id; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.worker_presence_layer
    ADD CONSTRAINT uq_worker_presence_layer_road_sub_event_id UNIQUE (road_sub_event_id);

-- worker_presence_layer worker_presence_layer_pkey; Type: CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.worker_presence_layer
    ADD CONSTRAINT worker_presence_layer_pkey PRIMARY KEY (id);

-- idx_notification_history_record; Type: INDEX; Schema: conadmin

CREATE INDEX idx_notification_history_record ON conadmin.notification_history USING btree (record_type, record_id);

-- idx_pending_road_event_id; Type: INDEX; Schema: conadmin

CREATE INDEX idx_pending_road_event_id ON conadmin.pending_road_event_history USING btree (pending_road_event_id);

-- idx_pending_road_events_external_id; Type: INDEX; Schema: conadmin

CREATE INDEX idx_pending_road_events_external_id ON conadmin.pending_road_events USING btree (external_id);

-- idx_related_road_event_id; Type: INDEX; Schema: conadmin

CREATE INDEX idx_related_road_event_id ON conadmin.pending_road_event_history USING btree (related_road_event_id);

-- idx_road_event_update_sources_created_at; Type: INDEX; Schema: conadmin

CREATE INDEX idx_road_event_update_sources_created_at ON conadmin.road_event_update_sources USING btree (created_at);

-- idx_road_event_update_sources_request_id; Type: INDEX; Schema: conadmin

CREATE INDEX idx_road_event_update_sources_request_id ON conadmin.road_event_update_sources USING btree (request_id);

-- idx_road_event_update_sources_road_event_id; Type: INDEX; Schema: conadmin

CREATE INDEX idx_road_event_update_sources_road_event_id ON conadmin.road_event_update_sources USING btree (road_event_id);

-- idx_road_event_update_sources_source_type; Type: INDEX; Schema: conadmin

CREATE INDEX idx_road_event_update_sources_source_type ON conadmin.road_event_update_sources USING btree (source_type);

-- idx_road_sub_events_v2_road_event_id; Type: INDEX; Schema: conadmin

CREATE INDEX idx_road_sub_events_v2_road_event_id ON conadmin.road_sub_events_v2 USING btree (road_event_id);

-- idx_sub_event_common_name; Type: INDEX; Schema: conadmin

CREATE INDEX idx_sub_event_common_name ON conadmin.road_sub_event_v2_common_route_names USING btree (common_name);

-- idx_update_source_field_device_summaries_update_source_id; Type: INDEX; Schema: conadmin

CREATE INDEX idx_update_source_field_device_summaries_update_source_id ON conadmin.update_source_field_device_summaries USING btree (update_source_id);

-- idx_update_source_recording_summaries_update_source_id; Type: INDEX; Schema: conadmin

CREATE INDEX idx_update_source_recording_summaries_update_source_id ON conadmin.update_source_recording_summaries USING btree (update_source_id);

-- idx_update_source_report_summaries_update_source_id; Type: INDEX; Schema: conadmin

CREATE INDEX idx_update_source_report_summaries_update_source_id ON conadmin.update_source_report_summaries USING btree (update_source_id);

-- field_device_audits field_device_audits_device_id_fkey; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.field_device_audits
    ADD CONSTRAINT field_device_audits_device_id_fkey FOREIGN KEY (device_id) REFERENCES conadmin.field_devices(id);

-- field_device_its_inventory_ids field_device_its_inventory_ids_field_device_id_fkey; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.field_device_its_inventory_ids
    ADD CONSTRAINT field_device_its_inventory_ids_field_device_id_fkey FOREIGN KEY (field_device_id) REFERENCES conadmin.field_devices(id);

-- lanes fk_base_layer_id; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.lanes
    ADD CONSTRAINT fk_base_layer_id FOREIGN KEY (base_layer_id) REFERENCES conadmin.base_layer(id);

-- base_layer fk_base_layer_road_sub_event_id; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.base_layer
    ADD CONSTRAINT fk_base_layer_road_sub_event_id FOREIGN KEY (road_sub_event_id) REFERENCES conadmin.road_sub_events_v2(key);

-- road_sub_events_v2 fk_delay_code; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_sub_events_v2
    ADD CONSTRAINT fk_delay_code FOREIGN KEY (delay_code) REFERENCES conadmin.delay_choices_v2(code);

-- event_recurrences_aud fk_event_recurrences_aud_on_rev; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.event_recurrences_aud
    ADD CONSTRAINT fk_event_recurrences_aud_on_rev FOREIGN KEY (rev) REFERENCES conadmin.revinfo(rev);

-- update_source_field_device_summaries fk_field_device_summary_device; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.update_source_field_device_summaries
    ADD CONSTRAINT fk_field_device_summary_device FOREIGN KEY (field_device_id) REFERENCES conadmin.field_devices(id) ON DELETE SET NULL;

-- update_source_field_device_summaries fk_field_device_summary_update_source; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.update_source_field_device_summaries
    ADD CONSTRAINT fk_field_device_summary_update_source FOREIGN KEY (update_source_id) REFERENCES conadmin.road_event_update_sources(id) ON DELETE CASCADE;

-- pending_road_events_aud fk_pending_road_events_aud_on_rev; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.pending_road_events_aud
    ADD CONSTRAINT fk_pending_road_events_aud_on_rev FOREIGN KEY (rev) REFERENCES conadmin.revinfo(rev);

-- projects_v2 fk_projects_on_contractor_fk; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.projects_v2
    ADD CONSTRAINT fk_projects_on_contractor_fk FOREIGN KEY (contractor_fk) REFERENCES conadmin.contractor_choices_v2(key) ON UPDATE CASCADE ON DELETE RESTRICT;

-- projects_v2_aud fk_projects_v2_aud_on_rev; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.projects_v2_aud
    ADD CONSTRAINT fk_projects_v2_aud_on_rev FOREIGN KEY (rev) REFERENCES conadmin.revinfo(rev);

-- update_source_recording_summaries fk_recording_summary_update_source; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.update_source_recording_summaries
    ADD CONSTRAINT fk_recording_summary_update_source FOREIGN KEY (update_source_id) REFERENCES conadmin.road_event_update_sources(id) ON DELETE CASCADE;

-- update_source_report_summaries fk_report_summary_update_source; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.update_source_report_summaries
    ADD CONSTRAINT fk_report_summary_update_source FOREIGN KEY (update_source_id) REFERENCES conadmin.road_event_update_sources(id) ON DELETE CASCADE;

-- revchanges fk_revchanges_on_rev; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.revchanges
    ADD CONSTRAINT fk_revchanges_on_rev FOREIGN KEY (rev) REFERENCES conadmin.revinfo(rev);

-- field_device_road_event_assignments fk_road_event_device_assignment_device; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.field_device_road_event_assignments
    ADD CONSTRAINT fk_road_event_device_assignment_device FOREIGN KEY (field_device_id) REFERENCES conadmin.field_devices(id) ON UPDATE CASCADE ON DELETE CASCADE;

-- field_device_road_event_assignments fk_road_event_device_assignment_event; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.field_device_road_event_assignments
    ADD CONSTRAINT fk_road_event_device_assignment_event FOREIGN KEY (road_event_id) REFERENCES conadmin.road_events(id) ON UPDATE CASCADE ON DELETE CASCADE;

-- road_sub_events_v2 fk_road_event_id; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_sub_events_v2
    ADD CONSTRAINT fk_road_event_id FOREIGN KEY (road_event_id) REFERENCES conadmin.road_events(id);

-- road_event_update_sources_aud fk_road_event_update_sources_aud_on_rev; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_event_update_sources_aud
    ADD CONSTRAINT fk_road_event_update_sources_aud_on_rev FOREIGN KEY (rev) REFERENCES conadmin.revinfo(rev);

-- road_event_update_sources fk_road_event_update_sources_road_event; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_event_update_sources
    ADD CONSTRAINT fk_road_event_update_sources_road_event FOREIGN KEY (road_event_id) REFERENCES conadmin.road_events(id) ON DELETE CASCADE;

-- road_event_work_types_aud fk_road_event_work_types_aud_on_rev; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_event_work_types_aud
    ADD CONSTRAINT fk_road_event_work_types_aud_on_rev FOREIGN KEY (rev) REFERENCES conadmin.revinfo(rev);

-- road_event_work_types fk_road_event_work_types_on_road_event; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_event_work_types
    ADD CONSTRAINT fk_road_event_work_types_on_road_event FOREIGN KEY (road_event_id) REFERENCES conadmin.road_events(id);

-- road_event_work_types fk_road_event_work_types_road_event; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_event_work_types
    ADD CONSTRAINT fk_road_event_work_types_road_event FOREIGN KEY (road_event_id) REFERENCES conadmin.road_events(id) ON DELETE CASCADE;

-- road_events_aud fk_road_events_aud_on_rev; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_events_aud
    ADD CONSTRAINT fk_road_events_aud_on_rev FOREIGN KEY (rev) REFERENCES conadmin.revinfo(rev);

-- road_events_have_towns fk_road_events_have_towns_road_event; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_events_have_towns
    ADD CONSTRAINT fk_road_events_have_towns_road_event FOREIGN KEY (road_event_id) REFERENCES conadmin.road_events(id) ON DELETE CASCADE;

-- road_events_have_towns fk_road_events_have_towns_town; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_events_have_towns
    ADD CONSTRAINT fk_road_events_have_towns_town FOREIGN KEY (town_key) REFERENCES conadmin.town_choices(key) ON DELETE RESTRICT;

-- speed_reduction_layer fk_speed_reduction_layer_road_sub_event_id; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.speed_reduction_layer
    ADD CONSTRAINT fk_speed_reduction_layer_road_sub_event_id FOREIGN KEY (road_sub_event_id) REFERENCES conadmin.road_sub_events_v2(key);

-- road_sub_event_v2_common_route_names fk_sub_event; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_sub_event_v2_common_route_names
    ADD CONSTRAINT fk_sub_event FOREIGN KEY (road_sub_event_id) REFERENCES conadmin.road_sub_events_v2(key) ON DELETE CASCADE;

-- update_source_field_device_summaries_aud fk_update_source_field_device_summaries_aud_on_rev; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.update_source_field_device_summaries_aud
    ADD CONSTRAINT fk_update_source_field_device_summaries_aud_on_rev FOREIGN KEY (rev) REFERENCES conadmin.revinfo(rev);

-- update_source_recording_summaries_aud fk_update_source_recording_summaries_aud_on_rev; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.update_source_recording_summaries_aud
    ADD CONSTRAINT fk_update_source_recording_summaries_aud_on_rev FOREIGN KEY (rev) REFERENCES conadmin.revinfo(rev);

-- update_source_report_summaries_aud fk_update_source_report_summaries_aud_on_rev; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.update_source_report_summaries_aud
    ADD CONSTRAINT fk_update_source_report_summaries_aud_on_rev FOREIGN KEY (rev) REFERENCES conadmin.revinfo(rev);

-- worker_presence_layer fk_worker_presence_layer_road_sub_event_id; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.worker_presence_layer
    ADD CONSTRAINT fk_worker_presence_layer_road_sub_event_id FOREIGN KEY (road_sub_event_id) REFERENCES conadmin.road_sub_events_v2(key);

-- lanes_aud lanes_aud_rev_fkey; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.lanes_aud
    ADD CONSTRAINT lanes_aud_rev_fkey FOREIGN KEY (rev) REFERENCES conadmin.revinfo(rev);

-- project_contacts project_contacts_contact_id_fkey; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.project_contacts
    ADD CONSTRAINT project_contacts_contact_id_fkey FOREIGN KEY (contact_id) REFERENCES conadmin.contact_choices_v2(key) ON UPDATE CASCADE ON DELETE CASCADE;

-- project_contacts project_contacts_contact_type_id_fkey; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.project_contacts
    ADD CONSTRAINT project_contacts_contact_type_id_fkey FOREIGN KEY (contact_type_id) REFERENCES conadmin.contact_type(id) ON UPDATE CASCADE ON DELETE RESTRICT;

-- project_contacts project_contacts_project_id_fkey; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.project_contacts
    ADD CONSTRAINT project_contacts_project_id_fkey FOREIGN KEY (project_id) REFERENCES conadmin.projects_v2(key) ON UPDATE CASCADE ON DELETE CASCADE;

-- road_events road_events_project_key_fkey; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_events
    ADD CONSTRAINT road_events_project_key_fkey FOREIGN KEY (project_key) REFERENCES conadmin.projects_v2(key);

-- road_events road_events_recurrence_id_fkey; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_events
    ADD CONSTRAINT road_events_recurrence_id_fkey FOREIGN KEY (recurrence_id) REFERENCES conadmin.event_recurrences(id);

-- road_sub_events_v2_aud road_sub_events_v2_aud_rev_fkey; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_sub_events_v2_aud
    ADD CONSTRAINT road_sub_events_v2_aud_rev_fkey FOREIGN KEY (rev) REFERENCES conadmin.revinfo(rev);

-- road_sub_events_v2 road_sub_events_v2_recurrence_id_fkey; Type: FK CONSTRAINT; Schema: conadmin

ALTER TABLE ONLY conadmin.road_sub_events_v2
    ADD CONSTRAINT road_sub_events_v2_recurrence_id_fkey FOREIGN KEY (recurrence_id) REFERENCES conadmin.event_recurrences(id);

-- Built-in contact types required by the application.
INSERT INTO conadmin.contact_type (id, code, name) VALUES (1, 'R', 'Resident Engineer');
INSERT INTO conadmin.contact_type (id, code, name) VALUES (2, 'T', 'Traffic Control');
INSERT INTO conadmin.contact_type (id, code, name) VALUES (3, 'O', 'Other');
INSERT INTO conadmin.contact_type (id, code, name) VALUES (4, 'E', 'Emergency');
INSERT INTO conadmin.contact_type (id, code, name) VALUES (5, 'P', 'Project Update');
SELECT pg_catalog.setval('conadmin.contact_type_id_seq', 5, true);
