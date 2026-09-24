package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class ComplainantUuidDto {
    private UUID uuid;
    private Boolean isComplainant;
    private Boolean isRespondent;
}
