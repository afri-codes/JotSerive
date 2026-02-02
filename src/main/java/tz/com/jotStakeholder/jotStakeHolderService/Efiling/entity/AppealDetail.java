package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

@Entity
@Table(name = "stakeholder_appeal_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class AppealDetail extends BaseModel {


  @Column(nullable = false, columnDefinition = "text")
  private String reason;

  @Column(name = "case_reference", length = 255)
  private String caseReference;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "admission_id", foreignKey = @ForeignKey(name = "appeal_details_admission_id_foreign"))
  private Admission admission;

  @Column(name = "criminal_id")
  private Long criminalId;

  @Column(name = "civil_id")
  private Long civilId;

  @Column(name = "is_interlocutory")
  private Boolean isInterlocutory = false;

}