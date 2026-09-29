package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

@Entity
@Table(name = "stakeholder_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Documents extends BaseModel {

    @Column(nullable = false, name = "name")
    private String name;

    @Column(nullable = false, name = "path")
    private String path;


    @Column(nullable = false, name = "file")
    private String file;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "admission_id")
    private Admission admission;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "appeal_notice_id")
    private AppealNotice appealNotice;


    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "reply_submission_id")
    private ReplySubmission replySubmission;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "memorandum_id")
    private MemorandumAppeal memorandumAppeal;

}
