package tz.com.jotStakeholder.jotStakeHolderService.Events;


import lombok.Data;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.AdmissionDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ComplainantDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.LegalPractitionerDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.RespondentDto;

import java.util.List;

@Data
public class CaseECMSAdmissionDto {

    private String reference;
    private AdmissionDto admission;
    private List<ComplainantDto> complainants;
    private List<RespondentDto> respondents;
    private List<LegalPractitionerDto> legalPractitioners;
}
