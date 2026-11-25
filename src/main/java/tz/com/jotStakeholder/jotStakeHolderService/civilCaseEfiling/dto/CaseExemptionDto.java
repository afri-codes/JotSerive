package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.entities.CourtExemption;
import tz.com.jotStakeholder.jotStakeHolderService.validation.LookupExists;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseExemptionDto {

    @NotNull
    @LookupExists(
            entity = CourtExemption.class,
            message = "Exemption type is required"
    )
    private UUID exemptionTypeUuid;
    private String file;
    private String path;
    private String byLawExemption;

}