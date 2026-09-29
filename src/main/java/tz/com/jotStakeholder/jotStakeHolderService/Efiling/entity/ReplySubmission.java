package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.entities.SubmissionTypes;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "stakeholder_reply_submissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReplySubmission extends BaseModel {

    @Column(name = "reply_date", nullable = false)
    private LocalDate replyDate;

    @Column(name = "reply_content", nullable = false, columnDefinition = "text")
    private String replyContent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "submission_type_id", foreignKey = @ForeignKey(name = "reply_submissions_submission_type_id_foreign"))
    private SubmissionTypes submissionType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "civil_id", foreignKey = @ForeignKey(name = "reply_submissions_civil_id_foreign"))
    private Civil civil;

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "sent_by", foreignKey = @ForeignKey(name = "reply_submissions_sent_by_foreign"))
//    private Profile sentBy;

    @Column(name = "case_reference", length = 255)
    private String caseReference;

    @Column(name = "notice_reference", length = 255)
    private String noticeReference;

    @Column(name = "appeal_reference", length = 255)
    private String appealReference;

    @Column(name = "has_court_fee", nullable = false)
    private Boolean hasCourtFee = false;

    @Column(name = "status")
    private Boolean status = false;

    @Column(name = "admission_id", nullable = false)
    private Long admissionId = 0L;

    @Column(name = "case_register_id")
    private Long caseRegisterId;

    @Column(name = "court_id")
    private Long courtId;

    @Column(name = "document_number", columnDefinition = "text")
    private String documentNumber;

    @Column(columnDefinition = "text")
    private String reason;

    @Column(name = "active")
    private Boolean active = true;

    @Column(name = "invoices_id")
    private Long invoicesId;

    @Column(name = "is_old_document")
    private Boolean isOldDocument = false;

    @OneToMany(mappedBy = "reply", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReplyDocument> replyDocuments;

    @Column(name = "label")
    @Enumerated(EnumType.STRING)
    private Labels label;


    @Column(name = "case_no")
    private String caseNumber;


}
