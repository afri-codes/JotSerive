package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.responses.AdmissionNatureResponseDto;

import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillOfCostDto {

        private String referenceNumber;
        private AdmissionDto admission;
        List<BillCostDto> bills;
        List<ComplainantDto> complainant;
        List<RespondentDto> respondent;
        private CaseExemptionDto caseExemption;
        List<LegalPractitionerDto> legalPractitioner;
        List<AdmissionNatureResponseDto> nature;
        ExistingComplainantsDto existingComplainants;
        ExistingRespondentsDto existingRespondent;

}
