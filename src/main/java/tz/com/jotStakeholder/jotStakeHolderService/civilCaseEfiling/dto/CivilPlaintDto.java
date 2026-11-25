package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;


import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CivilPlaintDto {

    private CaseAdmissionDto admission;
    List<CaseComplainantDto> complainant;
    List<CaseRespondentDto> respondent;
    private CaseExemptionDto caseExemption;
    List<CaseLegalPractitionerDto> legalPractitioner;
    @NotNull
    private String apiKey;

}
