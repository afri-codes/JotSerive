package tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CourtResponseDto {
    private List<CourtDto> courts; // Adjust field name as per API response

}
