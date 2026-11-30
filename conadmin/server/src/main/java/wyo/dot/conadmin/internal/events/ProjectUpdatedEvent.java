package wyo.dot.conadmin.internal.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import wyo.dot.protobuf.conadmin.ProjectUpdated;

@Getter
public class ProjectUpdatedEvent extends ApplicationEvent {
  private final ProjectUpdated projectUpdated;

  public ProjectUpdatedEvent(Object source, ProjectUpdated projectUpdated) {
    super(source);
    this.projectUpdated = projectUpdated;
  }
}
