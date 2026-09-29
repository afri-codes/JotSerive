package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "stakeholder_appeal_notices", uniqueConstraints = { @UniqueConstraint(columnNames = "notice_code"), @UniqueConstraint(columnNames = "notice_reference")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppealNotice extends BaseModel {

    @Column(name = "reference_number", unique = true)
    private String referenceNumber;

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

    @Column(name = "court_submission_id")
    private Long courtSubmissionId;
    @Column(name = "court_id")
    private Long courtId;
    @Column(name = "district_id")
    private Long districtId;
    @Column(name = "profile_id")
    private Long profileId;
    @Column(name = "notice_code")
    private String noticeCode;
    @Column(name = "notice_no")
    private String noticeNo;
    @Column(name = "notice_year")
    private String noticeYear;
    @Column(nullable = false)
    private Boolean isAdmitted = false;
    @Column(nullable = false)
    private String urgency = "ordinary";
    @Column(name = "urgent_reason", columnDefinition = "TEXT")
    private String urgentReason;
    @Column(name = "case_register_id")
    private Integer caseRegisterId;
    @Column(name = "submit_memorandum", nullable = false)
    private Boolean submitMemorandum = false;
    @Column(nullable = false)
    private Boolean approve = false;
    @Column(name = "memorandum_to_coa", nullable = false)
    private Boolean memorandumToCoa = false;
    @Column(name = "admitted_memorandum")
    private Boolean admittedMemorandum;
    @Column(nullable = false)
    private Boolean isApplication;
    @Column(name = "appeal_reference")
    private String appealReference;
    @Column(name = "appeal_name")
    private String appealName;
    @Column(name = "case_subtype_id")
    private Long caseSubtypeId;
    @Column(name = "complainant_id")
    private Long complainantId;
    @Column(name = "respondent_id")
    private Long respondentId;
    private Boolean isStay;
    @Column(name = "application_type_id")
    private UUID applicationTypeId;
    @Column(name = "label")
    @Enumerated(EnumType.STRING)
    private Labels label;
}