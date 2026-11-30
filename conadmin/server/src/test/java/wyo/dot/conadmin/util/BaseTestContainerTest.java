package wyo.dot.conadmin.util;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Shared Postgres + Kafka containers and per-test database truncation.
 *
 * <p>Defaults to {@link SpringBootTest.WebEnvironment#NONE}: it is the cheapest option, and it
 * avoids evaluating the springdoc/actuator auto-configuration that reads {@code server.port}. That
 * matters because the root {@code .env} is imported by {@code application.yaml} via {@code
 * spring.config.import}, and an un-substituted {@code SERVER_PORT={{SERVER_PORT}}} there fails
 * Integer conversion and takes the whole context down. Subclasses needing HTTP should re-declare
 * {@code @SpringBootTest(webEnvironment = RANDOM_PORT)}, which overrides this and sets
 * {@code server.port=0}.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Import(PermitAllTestSecurityConfiguration.class)
public abstract class BaseTestContainerTest {
  static final PostgreSQLContainer<?> postgreSQLContainer =
      new PostgreSQLContainer<>(
          DockerImageName.parse("postgis/postgis:16-master").asCompatibleSubstituteFor("postgres"));

  static final KafkaContainer kafkaContainer = new KafkaContainer("apache/kafka:3.8.0");

  static {
    postgreSQLContainer.start();
    kafkaContainer.start();
  }

  @DynamicPropertySource
  static void configureProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgreSQLContainer::getJdbcUrl);
    registry.add("spring.datasource.password", postgreSQLContainer::getPassword);
    registry.add("spring.datasource.username", postgreSQLContainer::getUsername);
    registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    registry.add("spring.kafka.bootstrap-servers", kafkaContainer::getBootstrapServers);
  }

  @Autowired private JdbcTemplate jdbcTemplate;

  /**
   * Reference data seeded by a Flyway migration rather than by tests. Nothing re-inserts it, so
   * truncating it once would leave every later test in the JVM resolving contact types against an
   * empty table. Seeded by the schema snapshot; project_contacts.contact_type_id is ON DELETE RESTRICT.
   *
   * <p>All other application tables start empty.
   */
  private static final String SEEDED_REFERENCE_TABLES = "'contact_type'";

  @BeforeEach
  void resetDatabaseState() {
    // Fast truncation of data without dropping the schema tables themselves.
    // Table names must be schema-qualified: the application's tables all live in `conadmin`,
    // which is not on the connection's search_path, so a bare TRUNCATE cannot resolve them.
    // A single TRUNCATE over every table is markedly faster than one statement per table, and
    // CASCADE means foreign key ordering does not matter.
    jdbcTemplate.execute(
        """
                DO $$
                DECLARE
                    tables text;
                BEGIN
                    SELECT string_agg(format('%%I.%%I', schemaname, tablename), ', ')
                      INTO tables
                      FROM pg_tables
                     WHERE schemaname = 'conadmin'
                       AND tablename NOT IN (%s);

                    IF tables IS NOT NULL THEN
                        EXECUTE 'TRUNCATE TABLE ' || tables || ' RESTART IDENTITY CASCADE';
                    ELSE
                        RAISE EXCEPTION 'No tables found in schema conadmin - has Flyway run?';
                    END IF;
                END $$;
                """
            .formatted(SEEDED_REFERENCE_TABLES));
  }
}
