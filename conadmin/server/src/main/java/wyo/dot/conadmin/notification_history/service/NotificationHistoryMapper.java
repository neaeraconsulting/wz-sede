package wyo.dot.conadmin.notification_history.service;

import org.mapstruct.Mapper;
import wyo.dot.conadmin.notification_history.repo.NotificationHistoryDbo;

@Mapper
public interface NotificationHistoryMapper {

  NotificationHistoryGetDto toDto(NotificationHistoryDbo dbo);
}
