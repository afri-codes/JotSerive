package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;


import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "stakeholder_civil_assignments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CivilAssignment extends BaseModel {


    @Column(name = "assignment_date", nullable = false)
    private LocalDate assignmentDate;

    @Column(nullable = false)
    private String mode;

    @Column(nullable = false)
    private String reason;

    @Column(name = "position", nullable = false)
    private Short position = 1;

    @Column(nullable = false)
    private Boolean status = true;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "civil_id")
    private Long civilId;

    @Column(name = "case_reference", nullable = false)
    private String caseReference;

    @Column(name = "profile_id")
    private Long profileId;


    @Column(name = "is_reopen", nullable = false)
    private Boolean isReopen = false;

    @Column(name = "assigned_by")
    private Long assignedBy;

    @Column(name = "change_request")
    private String changeRequest;

    @Column(name = "change_status", nullable = false)
    private Boolean changeStatus = false;

    @Column(name = "remove_reason")
    private String removeReason;


    @Column(name = "seniority_id")
    private Long seniorityId;

    @Column(name = "civil_judgement_id")
    private Long civilJudgementId;

    @Column(name = "decided_case")
    private Boolean decidedCase = false;

    @Column(name = "decree_id")
    private Long decreeId;

    @Column(name = "drawn_order_id")
    private Long drawnOrderId;

    @Column(name = "proceeding_id")
    private Long proceedingId;

    @Column(name = "civil_proceeding_id")
    private Long civilProceedingId;

    @Column(name = "rilling_order_id")
    private Long rillingOrderId;

    @Column(name = "rulling_order_id")
    private Long rullingOrderId;

    @Column(name = "request_id", unique = true)
    private String requestId;

    @Column(name = "assigned_to")
    private String assignedName;
}

