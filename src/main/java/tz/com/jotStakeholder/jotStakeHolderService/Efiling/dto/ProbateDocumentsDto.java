package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProbateDocumentsDto {
    private String orders;
    private String grants;
    private ProbateDecisionDto ruling;
    private String accountsEstate;
}
