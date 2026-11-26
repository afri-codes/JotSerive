package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.entities.ExecutionMode;

@Entity
@Table(name = "stakeholder_admission_execution_mode")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdmissionExecutionMode extends BaseModel {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "admission_id", nullable = false, foreignKey = @ForeignKey(name = "admission_execution_mode_admission_id_foreign"))
  private Admission admission;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "execution_mode_id", nullable = false, foreignKey = @ForeignKey(name = "admission_execution_mode_nature_id_foreign"))
  private ExecutionMode executionMode;


}
