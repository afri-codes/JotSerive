package tz.com.jotStakeholder.jotStakeHolderService.Efiling.responses;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GenericResponseDto {

    private String caseReference;
    private String enablingLaw;
    private String oathParticular;
    private AdmissionResponseDto admission;
    List<ComplainantDto> complainant;
    List<RespondentDto> respondent;
    private CaseExemptionDto caseExemption;
    List<LegalPractitionerDto> legalPractitioner;
    ExistingComplainantsDto existingComplainants;
    ExistingRespondentsDto existingRespondents;

}
