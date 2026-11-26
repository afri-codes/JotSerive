package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ArrayPartiesUuids {

    @NotNull
    private UUID uuid;
    private Boolean isComplainant = true;
    private Boolean isRespondent = false;
}
