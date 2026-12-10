package wyo.dot.conadmin.tim;

import static org.mockito.Mockito.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;
import wyo.dot.conadmin.internal.events.TimDeleteEvent;
import wyo.dot.conadmin.internal.events.TimSyncEvent;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.WorkZoneType;

class TimPublishingTransactionTest {
  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withUserConfiguration(
              TestConfiguration.class,
              TimPublishingConfiguration.class,
              TimPublishingListener.class)
          .withPropertyValues("tim.publishing.enabled=true");

  @Test
  void publishesOnlyAfterCommitAndDiscardsRolledBackEvents() {
    runner.run(
        context -> {
          var publisher = context.getBean(TimPublisher.class);
          var transactions = new TransactionTemplate(context.getBean(TestTransactionManager.class));
          var roadEvent = new RoadEventDbo();
          transactions.executeWithoutResult(
              status -> {
                context.publishEvent(new TimSyncEvent(this, roadEvent, 42, WorkZoneType.STATIC));
                context.publishEvent(new TimDeleteEvent(this, List.of(7L), WorkZoneType.STATIC));
                verifyNoInteractions(publisher);
              });
          verify(publisher).publish(new TimPublication(roadEvent, 42, WorkZoneType.STATIC));
          verify(publisher).delete(List.of(7L), WorkZoneType.STATIC);
          clearInvocations(publisher);

          transactions.executeWithoutResult(
              status -> {
                context.publishEvent(new TimSyncEvent(this, roadEvent, 42, WorkZoneType.STATIC));
                context.publishEvent(new TimDeleteEvent(this, List.of(7L), WorkZoneType.STATIC));
                status.setRollbackOnly();
              });
          verifyNoInteractions(publisher);
        });
  }

  @Configuration(proxyBeanMethods = false)
  @EnableTransactionManagement
  static class TestConfiguration {
    @Bean
    TimPublisher customTimPublisher() {
      return mock(TimPublisher.class);
    }

    @Bean
    TestTransactionManager transactionManager() {
      return new TestTransactionManager();
    }
  }

  /** Coordinates Spring transaction callbacks without a database or external services. */
  static class TestTransactionManager extends AbstractPlatformTransactionManager {
    @Override
    protected Object doGetTransaction() {
      return new Object();
    }

    @Override
    protected void doBegin(Object transaction, TransactionDefinition definition) {}

    @Override
    protected void doCommit(DefaultTransactionStatus status) {}

    @Override
    protected void doRollback(DefaultTransactionStatus status) {}
  }
}
