package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

import java.time.LocalDate;

@Entity
@Table(name = "stakeholder_decisions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Decision extends BaseModel {
    @Column(name = "case_reference")
    private String caseReference;

    @Column(name = "appeal_reference")
    private String appealReference;

    @Column(name = "notice_reference")
    private String noticeReference;

    @Column(name = "decision_type")
    private String decisionType;

    @Column(name = "reference_number")
    private String referenceNumber;

    @Column(name = "decision_date")
    private LocalDate decisionDate;

    @Column(name = "decision", columnDefinition = "TEXT")
    private String decision;

    @Column(name = "proceedings", columnDefinition = "TEXT")
    private String proceedings;
}
