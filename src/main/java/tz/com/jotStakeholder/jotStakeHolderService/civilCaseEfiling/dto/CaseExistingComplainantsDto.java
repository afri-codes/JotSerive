package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaseExistingComplainantsDto {
    @NotNull
    List<ArrayPartiesUuids> complainantUuids;
}
