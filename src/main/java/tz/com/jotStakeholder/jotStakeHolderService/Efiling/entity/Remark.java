package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;

import java.time.LocalDate;




@Entity
@Table(name = "stakeholder_remarks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Remark extends BaseModel {

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, columnDefinition = "text")
    private String reason;

    @Column(name = "label")
    @Enumerated(EnumType.STRING)
    private Labels label;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "admission_id", foreignKey = @ForeignKey(name = "remarks_admission_id_foreign"))
    private Admission admission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "reply_submission_id")
    private ReplySubmission replySubmission;


    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "appeal_notice_id")
    private AppealNotice appealNotice;


}
