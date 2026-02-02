package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CourtSubmissionResponseDto {
    private List<CourtSubmissionDto> court_submissions;

}
