package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.entities.Nature;


@Entity
@Table(name = "stakeholder_admission_nature")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdmissionNature extends BaseModel {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "admission_id", nullable = false, foreignKey = @ForeignKey(name = "admission_nature_admission_id_foreign"))
  private Admission admission;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "nature_id", nullable = false, foreignKey = @ForeignKey(name = "admission_nature_nature_id_foreign"))
  private Nature nature;


}
