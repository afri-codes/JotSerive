package tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SubmissionTypeResponseDto {
    private List<SubmissionTypeDto> submission_types;

}
