package wyo.dot.conadmin.ipd_project;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;

/**
 * Represents an external construction project with relevant details, including contractor information, estimated
 * and actual contract amounts, project descriptions, and related metadata.The TMC Operator uses the IPD Project list
 * as a starting point to not only build the projects, but to identify which Resident Engineer is responsible for a project.
 */
@Getter
@Setter
@Entity
@Table(name = "ipd_project", schema = "conadmin")
public class IpdProjectDbo {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ipd_project_id_gen")
  @SequenceGenerator(
      name = "ipd_project_id_gen",
      sequenceName = "ipd_project_key_seq",
      allocationSize = 1)
  @Column(name = "key", nullable = false)
  private Integer id;

  @Size(max = 32) @Column(name = "project_num", length = 32)
  private String projectNum;

  @Size(max = 80) @Column(name = "project_name", length = 80)
  private String projectName;

  @Size(max = 40) @Column(name = "contractor_name", length = 40)
  private String contractorName;

  @Size(max = 40) @Column(name = "re_name", length = 40)
  private String reName;

  @Size(max = 9) @Column(name = "re_lead", length = 9)
  private String reLead;

  @Size(max = 20) @Column(name = "re_city", length = 20)
  private String reCity;

  @Size(max = 15) @Column(name = "re_phone", length = 15)
  private String rePhone;

  @Column(name = "eng_est_amt", precision = 12, scale = 2)
  private BigDecimal engEstAmt;

  @Column(name = "est_compl_dat")
  private OffsetDateTime estComplDat;

  @Column(name = "orig_cntrct_amt", precision = 12, scale = 2)
  private BigDecimal origCntrctAmt;

  @Column(name = "tot_cntrct_amt", precision = 12, scale = 2)
  private BigDecimal totCntrctAmt;

  @Size(max = 80) @Column(name = "p_description", length = 80)
  private String pDescription;

  @Size(max = 4000) @Column(name = "p_detailed_description", length = 4000)
  private String pDetailedDescription;

  @Override
  public final boolean equals(Object o) {
    if (this == o) return true;
    if (o == null) return false;
    Class<?> oEffectiveClass =
        o instanceof HibernateProxy
            ? ((HibernateProxy) o).getHibernateLazyInitializer().getPersistentClass()
            : o.getClass();
    Class<?> thisEffectiveClass =
        this instanceof HibernateProxy
            ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass()
            : this.getClass();
    if (thisEffectiveClass != oEffectiveClass) return false;
    IpdProjectDbo that = (IpdProjectDbo) o;
    return getId() != null && Objects.equals(getId(), that.getId());
  }

  @Override
  public final int hashCode() {
    return this instanceof HibernateProxy
        ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
        : getClass().hashCode();
  }
}
