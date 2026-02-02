package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;


@Entity
@Table(name = "stakeholder_case_exemptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseExemption extends BaseModel {


    @Column(name = "exemption_type", length = 255)
    private String exemptionType;

    @Column(length = 255)
    private String file;

    @Column(length = 255)
    private String path;

    @Column(name = "by_law_exemption", length = 255)
    private String byLawExemption;

    @Column(name = "reply_submission_id")
    private Long replySubmissionId;

    @Column(name = "appeal_reference")
    private Long appealReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_id", foreignKey = @ForeignKey(name = "case_exemptions_admission_id_foreign"))
    private Admission admission;

}
