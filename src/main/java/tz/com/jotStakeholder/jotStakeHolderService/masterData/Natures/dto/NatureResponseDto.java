package tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NatureResponseDto {
    private List<NatureDto> case_natures;

}
