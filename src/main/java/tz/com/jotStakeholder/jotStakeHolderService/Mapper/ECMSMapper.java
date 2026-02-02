package tz.com.jotStakeholder.jotStakeHolderService.Mapper;


import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ApplicationDto;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CaseECMSAdmissionDto;
public class ECMSMapper {

    private ECMSMapper() {}

    public static CaseECMSAdmissionDto toDto(
            String reference,
            ApplicationDto applicationDto
    ) {

        CaseECMSAdmissionDto dto = new CaseECMSAdmissionDto();
        dto.setReference(reference);
        dto.setAdmission(applicationDto.getAdmission());
        dto.setComplainants(applicationDto.getComplainant());
        dto.setRespondents(applicationDto.getRespondent());
        dto.setLegalPractitioners(applicationDto.getLegalPractitioner());

        return dto;
    }
}
