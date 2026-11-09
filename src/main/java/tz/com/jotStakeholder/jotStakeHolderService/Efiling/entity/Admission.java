package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;
import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;


@Entity
@Table(name = "stakeholder_admissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Admission extends BaseModel {


    @Column(name = "reference_number", unique = true)
    private String referenceNumber;

    @Column(unique = true)
    private Long reference;

    @Column(name = "submission_date", nullable = false)
    private LocalDate submissionDate;

    private String summary;

    private String prayers;

    @Column(nullable = false)
    private Boolean urgency;

    @Column(name = "urgent_reason")
    private String urgentReason;

    private String facts;

    @Column(name = "facts_verification")
    private String factsVerification;

    private String currency;

    private Double value;

    @Column(nullable = false)
    private Boolean status = true;

    @Column(name = "case_subtype_id")
    private Long caseSubtypeId;

    @Column(name = "case_subtype_uuid")
    private UUID caseSubtypeUuid;

    @Column(name = "court_submission_id")
    private Long courtSubmissionId;

    @Column(name = "court_submission_uuid")
    private UUID courtSubmissionUuid;

    @Column(name = "court_id")
    private Long courtId;

    @Column(name = "court_uuid")
    private UUID courtUuid;

    @Column(name = "district_id")
    private Long districtId;

    @Column(name = "profile_id")
    private Long profileId;

    @Column(name = "has_court_fee", nullable = false)
    private Boolean hasCourtFee = false;

    @Column(name = "admission_no")
    private String admissionNo;

    @Column(name = "admission_code")
    private String admissionCode;

    @Column(name = "complainant_id")
    private Long complainantId;

    @Column(name = "respondent_id")
    private Long respondentId;

    @Column(name = "admission_year")
    private String admissionYear;

    @Column(name = "is_government")
    private Boolean isGovernment = false;

    @Column(name = "case_reference")
    private String caseReference;

    @Column(name = "investigation_file_no")
    private String investigationFileNo;

    @Column(nullable = false)
    private Boolean revisions = false;

    @Column(name = "cma_reference")
    private Long cmaReference;

    @Column(name = "admission_number")
    private Long admissionNumber;

    @Column(name = "main_case_reference")
    private Long mainCaseReference;

    @Column(name = "respondent_profile_id")
    @ElementCollection
    private Long[] respondentProfileId;

    @Column(name = "case_category_id")
    private Long caseCategoryId;

    @Column(name = "label")
    @Enumerated(EnumType.STRING)
    private Labels label;

}

