package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

import java.time.LocalDate;
import java.time.LocalTime;


@Entity
@Table(name = "stakeholder_adjournments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class  Adjournment extends BaseModel {

    @Column(name = "stage_date")
    private LocalDate stageDate;

    @Column(name = "stage_time")
    private LocalTime stageTime;

    @Column(name = "adjournment_order", columnDefinition = "TEXT")
    private String order;

    @Column(name = "is_filed")
    private Boolean isFiled = true;

    @Column(name = "case_stage_id")
    private Long caseStageId;

    @Column(name = "case_stage_name")
    private String caseStageName;

    @Column(name = "case_id")
    private Long caseId;

    @Column(name = "coram_reference")
    private Long coramReference;

    @Column(name = "case_reference")
    private String caseReference;

    @Column(name = "criminal_id")
    private Long criminalId;

    @Column(name = "civil_id")
    private Long civilId;

    @Column(name = "appeal_reference")
    private String appealReference;

    @Column(name = "notice_reference")
    private String noticeReference;

    @Column(name = "profile_id")
    private Long profileId;

    @Column(name = "is_session")
    private Boolean isSession = false;

    @Column(name = "civil_appeal_id")
    private Long civilAppealId;

    @Column(name = "criminal_appeal_id")
    private Long criminalAppealId;

    @Column(name = "hearing_mode")
    private String hearingMode;

}
