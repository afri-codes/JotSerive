package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import java.time.LocalDate;

@Entity
@Table(name = "stakeholder_appeal_notices", uniqueConstraints = { @UniqueConstraint(columnNames = "notice_code"), @UniqueConstraint(columnNames = "notice_reference")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppealNotice extends BaseModel {

    @Column(name = "notice_reference", nullable = false)
    private String noticeReference;

    @Column(name = "submission_date", nullable = false)
    private LocalDate submissionDate;

    @Column(name = "particulars_notice", columnDefinition = "TEXT")
    private String particularsNotice;

    @Column(name = "fee_exemption")
    private String feeExemption;

    @Column(nullable = false)
    private Boolean published;

    @Column(name = "submitted_to_coa", nullable = false)
    private Boolean submittedToCoa = false;

    private Long caseReference;
    private Long courtSubmissionId;
    private Long courtId;
    private Long districtId;
    private Long profileId;

    private String noticeCode;
    private String noticeNo;
    private String noticeYear;

    @Column(nullable = false)
    private Boolean isAdmitted = false;

    @Column(nullable = false)
    private String urgency = "ordinary";

    @Column(columnDefinition = "TEXT")
    private String urgentReason;

    private Integer caseRegisterId;

    @Column(nullable = false)
    private Boolean submitMemorandum = false;

    @Column(nullable = false)
    private Boolean approve = false;

    @Column(nullable = false)
    private Boolean memorandumToCoa = false;

    private Boolean admittedMemorandum;
    private Boolean isApplication;

    private Long appealReference;
    private String appealName;
    private Long caseSubtypeId;
    private Long appealCaseReference;
    private Long complainantId;
    private Long respondentId;
    private Boolean isStay;
    private Long applicationTypeId;

}