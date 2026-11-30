package wyo.dot.conadmin.notification_history.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationHistoryRepository extends JpaRepository<NotificationHistoryDbo, Long> {

  @Query(
      """
      SELECT n FROM NotificationHistoryDbo n
      WHERE (cast(:notificationType as string) is null OR n.notificationType = :notificationType)
        AND (cast(:recordType as string) is null OR n.recordType = :recordType)
        AND (:recordId is null OR n.recordId = :recordId)
        AND (cast(:target as string) is null OR n.target = :target)
      """)
  Page<NotificationHistoryDbo> search(
      NotificationType notificationType,
      RecordType recordType,
      String recordId,
      NotificationTarget target,
      Pageable pageable);
}
