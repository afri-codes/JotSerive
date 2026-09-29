package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProbateDetailsDto {
    private String filingDate;
    private String caseReference;
    private String courtName;
    private String courtLevel;
    private String deceasedName;
    private List<ProbateAssignmentDto> assignedJudgeName;
    private List<AdministratorDto> administratorName;
    private List<DependantDto> dependants;
    private ProbateDocumentsDto documents;
}
