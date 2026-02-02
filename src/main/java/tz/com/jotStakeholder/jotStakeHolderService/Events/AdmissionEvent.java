package tz.com.jotStakeholder.jotStakeHolderService.Events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.AdmissionDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ComplainantDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.LegalPractitionerDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.RespondentDto;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionEvent {
    private String referenceNumber;
    private String caseReference;
    private String status;
    private AdmissionDto admission;
    private List<ComplainantDto> complainants;
    private List<RespondentDto> respondents;
    private List<LegalPractitionerDto> legalPractitioners;
}
