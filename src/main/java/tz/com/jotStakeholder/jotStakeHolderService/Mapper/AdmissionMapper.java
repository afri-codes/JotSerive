package tz.com.jotStakeholder.jotStakeHolderService.Mapper;


import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.AdmissionDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.AdmissionResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;

public class AdmissionMapper {

    private AdmissionMapper() {}

    public static AdmissionResponseDto toDto(Admission admission) {

        AdmissionResponseDto dto = new AdmissionResponseDto();
        dto.setSummary(admission.getSummary());
        dto.setPrayers(admission.getPrayers());
        dto.setUrgency(admission.getUrgency());
        dto.setUrgentReason(admission.getUrgentReason());
        dto.setFacts(admission.getFacts());
        dto.setCurrency(admission.getCurrency());
        dto.setValue(admission.getValue());
        dto.setCourtId(admission.getCourtId());
        dto.setCaseSubtypeId(admission.getCaseSubtypeId());

        return dto;
    }
}
