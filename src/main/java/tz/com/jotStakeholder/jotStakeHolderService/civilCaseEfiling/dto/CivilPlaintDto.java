package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CivilPlaintDto {

    private CaseAdmissionDto admission;

    private List<CaseComplainantDto> complainant;

    private List<CaseRespondentDto> respondent;

    private CaseExemptionDto caseExemption;

    private List<CaseLegalPractitionerDto> legalPractitioner;

    @NotEmpty(message = "At least one file must be provided")
    private List<@Valid DocumentFileReference> files;

}
