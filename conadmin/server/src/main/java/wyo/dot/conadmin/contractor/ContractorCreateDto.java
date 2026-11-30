package wyo.dot.conadmin.contractor;

import jakarta.validation.constraints.NotEmpty;
import java.io.Serializable;
import lombok.Data;

/**
 * DTO for {@link ContractorChoiceDbo}
 */
@Data
public class ContractorCreateDto implements Serializable {
  @NotEmpty String name;
  @NotEmpty String addr1;
  String addr2;
  @NotEmpty String city;
  @NotEmpty String state;
  @NotEmpty String zip;
  @NotEmpty String phone;
}
