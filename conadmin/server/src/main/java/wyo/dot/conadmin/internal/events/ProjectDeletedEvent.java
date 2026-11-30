package wyo.dot.conadmin.internal.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import wyo.dot.protobuf.conadmin.ProjectRemoved;

@Getter
public class ProjectDeletedEvent extends ApplicationEvent {
  private final ProjectRemoved deletedProto;

  public ProjectDeletedEvent(Object source, ProjectRemoved deletedProto) {
    super(source);
    this.deletedProto = deletedProto;
  }
}
