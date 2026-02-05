package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "stakeholder_civils", uniqueConstraints = {
        @UniqueConstraint(columnNames = "reference")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Civil extends BaseModel {


    @Column(nullable = false)
    private String reference;

    @Column(name = "filing_date", nullable = false)
    private LocalDate filingDate;

    @Column(name = "case_no", nullable = false)
    private String caseNo;

    @Column(name = "case_year", nullable = false)
    private String caseYear;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String prayers;

    private String urgency;

    @Column(name = "urgent_reason", columnDefinition = "TEXT")
    private String urgentReason;

    @Column(columnDefinition = "TEXT")
    private String facts;

    @Column(name = "facts_verification", columnDefinition = "TEXT")
    private String factsVerification;

    private String currency;
    private String value;

    @Column(name = "extended_jurisdiction")
    private Boolean extendedJurisdiction = false;

    // Foreign keys
    @Column(name = "case_subtype_id")
    private Long caseSubtypeId;

    @Column(name = "court_submission_id")
    private Long courtSubmissionId;

    @Column(name = "court_id")
    private Long courtId;

    @Column(name = "district_id")
    private Long districtId;

    @Column(name = "profile_id")
    private Long profileId;

    @Column(name = "admission_id")
    private Long admissionId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "has_appeal")
    private Boolean hasAppeal = false;

    @Column(name = "intention_to_appeal")
    private Boolean intentionToAppeal = false;

    @Column(name = "case_code")
    private String caseCode;

    @Column(name = "is_government")
    private Boolean isGovernment = false;

    @Column(name = "has_execution")
    private Boolean hasExecution = false;

    @Column(name = "complainant_id")
    private Long complainantId;

    @Column(name = "respondent_id")
    private Long respondentId;

    @Column(name = "has_reopen")
    private String hasReopen;

    @Column(name = "cma_case_reference")
    private Long cmaCaseReference;

    @Column(name = "on_mediation_process", columnDefinition = "TEXT")
    private String onMediationProcess;

    @Column(name = "change_request", columnDefinition = "TEXT")
    private String changeRequest;

    @Column(name = "change_status", nullable = false)
    private Boolean changeStatus = false;

    @Column(name = "mediation_status")
    private String mediationStatus;

    @Column(name = "intention_to_interlocutory_appeal", nullable = false)
    private Boolean intentionToInterlocutoryAppeal = false;

    @Column(name = "has_interlocutory_appeal", nullable = false)
    private Boolean hasInterlocutoryAppeal = false;

    @Column(name = "is_probate_close", nullable = false)
    private Boolean isProbateClose = false;

    @Column(name = "probate_close_order", columnDefinition = "TEXT")
    private String probateCloseOrder;

    @Column(name = "label")
    @Enumerated(EnumType.STRING)
    private Labels label;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "admission_id", insertable = false, updatable = false)
    private Admission admission;

}