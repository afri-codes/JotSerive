package tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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

    @JsonProperty("institutions")
    private List<InstitutionDto> institutionDtos;

}
