package tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CaseSubTypeResponseDto {
    private List<CaseSubtypeDto> case_subtypes;

}
