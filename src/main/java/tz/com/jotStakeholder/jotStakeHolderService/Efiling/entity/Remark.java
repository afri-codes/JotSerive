package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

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

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "label_id", foreignKey = @ForeignKey(name = "remarks_label_id_foreign"))
//    private Label label;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_id", foreignKey = @ForeignKey(name = "remarks_admission_id_foreign"))
    private Admission admission;

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "profile_id", foreignKey = @ForeignKey(name = "remarks_profile_id_foreign"))
//    private Profile profile;

    @Column(name = "reply_submission_id")
    private Long replySubmissionId;


}
