package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.entities.ExecutionMode;
import tz.com.jotStakeholder.jotStakeHolderService.validation.LookupExists;

@Getter
@Setter
public class ExecutionDto {

    @NotNull
    @LookupExists(
            entity = Admission.class,
            message = "Admission mode is required"
    )
    private String admissionId;

    @NotNull
    @LookupExists(
            entity = ExecutionMode.class,
            message = "Execution mode is required"
    )
    private String executionId;

}

