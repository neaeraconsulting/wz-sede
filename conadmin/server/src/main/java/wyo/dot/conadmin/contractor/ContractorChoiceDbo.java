package wyo.dot.conadmin.contractor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 *   Represents a person or other entity with an email address and phone number.
 *   Intended to list resident engineers, WYDOT contacts, and others.
 */
@Getter
@Setter
@Entity
@Table(name = "contractor_choices_v2", schema = "conadmin")
public class ContractorChoiceDbo {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "key", nullable = false)
  private Integer id;

  /**
   * Indicates whether the contractor is currently active (i.e., can be used by the end users for association with projects)
   */
  @Column(name = "active")
  private Boolean active;

  @Column(name = "name", length = Integer.MAX_VALUE)
  private String name;

  /**
   * The first address line (1234 Main Street)
   */
  @Column(name = "addr1", length = Integer.MAX_VALUE)
  private String addr1;

  /**
   * The second address line (ex: APT B)
   */
  @Column(name = "addr2", length = Integer.MAX_VALUE)
  private String addr2;

  @Column(name = "city", length = Integer.MAX_VALUE)
  private String city;

  @Column(name = "state", length = Integer.MAX_VALUE)
  private String state;

  @Column(name = "zip", length = Integer.MAX_VALUE)
  private String zip;

  @Column(name = "phone", length = Integer.MAX_VALUE)
  private String phone;
}
