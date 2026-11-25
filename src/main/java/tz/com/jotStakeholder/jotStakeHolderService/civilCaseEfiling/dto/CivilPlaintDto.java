package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CivilPlaintDto {

//    @Valid
//    @NotNull(message = "Admission details must be provided")
    private CaseAdmissionDto admission;
//
//    @Valid
//    @NotEmpty(message = "At least one complainant must be provided")
    private List<CaseComplainantDto> complainant;

//    @Valid
//    @NotEmpty(message = "At least one respondent must be provided")
    private List<CaseRespondentDto> respondent;

//    @Valid
    private CaseExemptionDto caseExemption;

//    @Valid
//    @NotEmpty(message = "At least one legal practitioner must be provided")
    private List<CaseLegalPractitionerDto> legalPractitioner;

}
