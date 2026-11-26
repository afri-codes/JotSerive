package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.entities.Nature;
import tz.com.jotStakeholder.jotStakeHolderService.validation.LookupExists;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseAdmissionNatureDto {
    @NotNull
    @LookupExists(
            entity = Nature.class,
            message = "Case nature is required"
    )
    private UUID natureUuid;
}