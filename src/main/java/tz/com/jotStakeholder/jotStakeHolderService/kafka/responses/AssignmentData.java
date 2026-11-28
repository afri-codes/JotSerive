package tz.com.jotStakeholder.jotStakeHolderService.kafka.responses;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentData {

    @JsonProperty("assignment_date")
    private LocalDate assignmentDate;

    private String mode;

    private String reason;

    private Integer position;

    private Boolean status;

    private Boolean active;

    @JsonProperty("civil_id")
    private Long civilId;

    @JsonProperty("case_reference")
    private String caseReference;

    @JsonProperty("profile_id")
    private Long profileId;


    @JsonProperty("is_reopen")
    private Boolean isReopen;

    @JsonProperty("assigned_by")
    private Long assignedBy;

    @JsonProperty("change_request")
    private String changeRequest;

    @JsonProperty("change_status")
    private Boolean changeStatus;

    @JsonProperty("remove_reason")
    private String removeReason;

    @JsonProperty("removed_by")
    private Long removedBy;

    @JsonProperty("seniority_id")
    private Long seniorityId;

    @JsonProperty("civil_judgement_id")
    private Long civilJudgementId;

    @JsonProperty("decided_case")
    private Boolean decidedCase;

    @JsonProperty("decree_id")
    private Long decreeId;

    @JsonProperty("drawn_order_id")
    private Long drawnOrderId;

    @JsonProperty("proceeding_id")
    private Long proceedingId;

    @JsonProperty("civil_proceeding_id")
    private Long civilProceedingId;

    @JsonProperty("rilling_order_id")
    private Long rillingOrderId;

    @JsonProperty("rulling_order_id")
    private Long rullingOrderId;

    @JsonProperty("request_id")
    private String requestId;

}

