package tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ApplicationTypeResponseDto {
    private List<ApplicationTypeDto> applicationTypeDtos;
}
