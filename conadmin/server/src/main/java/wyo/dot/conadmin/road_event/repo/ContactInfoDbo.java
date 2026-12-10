package wyo.dot.conadmin.road_event.repo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class ContactInfoDbo {
  @Column(name = "contact_first_name")
  private String firstName;

  @Column(name = "contact_last_name")
  private String lastName;

  @Column(name = "contact_email")
  private String email;

  @Column(name = "contact_phone_country_code")
  private Integer phoneCountryCode;

  @Column(name = "contact_phone_area_code")
  private Integer phoneAreaCode;

  @Column(name = "contact_phone_number")
  private String phoneNumber;
}
