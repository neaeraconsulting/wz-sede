package wyo.dot.conadmin.contact_type;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ContactTypeDto {

  @Schema(name = "id", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id")
  private Integer id;

  @NotNull @Schema(name = "name", example = "Resident Engineer", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("name")
  private String name;
}
