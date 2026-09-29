package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CoaApplicationDto {
    private String appealReference;
    private UUID courtSubmissionUuid;
    private String urgency;
    private String urgentReason;
    private UUID applicationTypeUuid;
    private String enablingLaw;
    private String prayers;
    private UUID caseSubtypeUuid;
    private String ninNumber;
    List<ComplainantDto> complainant;
    List<RespondentDto> respondent;
    private CaseExemptionDto caseExemption;
    List<LegalPractitionerDto> legalPractitioner;
    ExistingComplainantsDto existingComplainants;
    ExistingRespondentsDto existingRespondents;
}
