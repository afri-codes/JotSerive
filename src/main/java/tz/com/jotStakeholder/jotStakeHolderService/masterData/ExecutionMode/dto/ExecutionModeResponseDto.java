package tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExecutionModeResponseDto {
    private List<ExecutionModeDto> execution_mode;

}
