package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CourtExemptionResponseDto {
    private List<CourtExemptionDto> exemptions;

}
