package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class CivilAssignmentDto {

    private LocalDate assignmentDate;
    private String mode;
    private String reason;
    private Short position;
    private Boolean status;
    private Boolean active;
    private Long civilId;
    private String caseReference;
    private Long profileId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isReopen;
    private Long assignedBy;
    private String assignedTo;
    private String changeRequest;
    private Boolean changeStatus;
    private String removeReason;
    private Long removedBy;
    private Long seniorityId;
    private Long civilJudgementId;
    private Boolean decidedCase;
    private Long decreeId;
    private Long drawnOrderId;
    private Long proceedingId;
    private Long civilProceedingId;
    private Long rillingOrderId;
    private Long rullingOrderId;
    private String requestId;
}
