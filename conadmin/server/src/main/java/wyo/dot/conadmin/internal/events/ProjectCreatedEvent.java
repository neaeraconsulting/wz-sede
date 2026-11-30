package wyo.dot.conadmin.internal.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import wyo.dot.protobuf.conadmin.ProjectCreated;

@Getter
public class ProjectCreatedEvent extends ApplicationEvent {
  private final ProjectCreated projectCreated;

  public ProjectCreatedEvent(Object source, ProjectCreated projectCreated) {
    super(source);
    this.projectCreated = projectCreated;
  }
}
