package tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InstitutionResponseDto {
    private List<InstitutionDto> institutionDtos;

}
