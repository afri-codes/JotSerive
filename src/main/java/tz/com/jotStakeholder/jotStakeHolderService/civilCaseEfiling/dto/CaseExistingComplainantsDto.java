package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ArrayUuids;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaseExistingComplainantsDto {
    @NotNull
    List<ArrayUuids> complainantUuids;
}
