package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
        List<AdmissionNatureDto> nature;
        ExistingComplainantsDto existingComplainants;
        ExistingRespondentsDto existingRespondent;

}
