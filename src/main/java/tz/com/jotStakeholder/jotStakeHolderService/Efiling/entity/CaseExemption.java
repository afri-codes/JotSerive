package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.entities.CourtExemption;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.entities.SubmissionTypes;


@Entity
@Table(name = "stakeholder_case_exemptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseExemption extends BaseModel {

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "exemption_type_id")
    private CourtExemption courtExemption;


    @Column(length = 255)
    private String file;

    @Column(length = 255)
    private String path;

    @Column(name = "by_law_exemption", length = 255)
    private String byLawExemption;



    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "reply_submission_id")
    private ReplySubmission replySubmission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "memorandum_appeal_id")
    private MemorandumAppeal memorandumAppeal;

    @Column(name = "appeal_reference")
    private Long appealReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_id", foreignKey = @ForeignKey(name = "case_exemptions_admission_id_foreign"))
    private Admission admission;

}
