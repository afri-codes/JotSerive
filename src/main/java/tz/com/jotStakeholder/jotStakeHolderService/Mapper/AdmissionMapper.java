package tz.com.jotStakeholder.jotStakeHolderService.Mapper;

import tz.com.jotStakeholder.jotStakeHolderService.Efiling.responses.AdmissionResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;

public class AdmissionMapper {

    private AdmissionMapper() {}

    public static AdmissionResponseDto toDto(Admission admission) {

        AdmissionResponseDto dto = new AdmissionResponseDto();
        dto.setReferenceNumber(admission.getReferenceNumber());
        dto.setSummary(admission.getSummary());
        dto.setPrayers(admission.getPrayers());
        dto.setUrgency(admission.getUrgency());
        dto.setUrgentReason(admission.getUrgentReason());
        dto.setFacts(admission.getFacts());
        dto.setFactsVerification(admission.getFactsVerification());
        dto.setCurrency(admission.getCurrency());
        dto.setValue(admission.getValue());
        dto.setHasCourtFee(admission.getHasCourtFee());
        dto.setCourtId(admission.getCourtId());
        dto.setCourtSubmissionId(admission.getCourtSubmissionId());
        dto.setCaseSubtypeId(admission.getCaseSubtypeId());

        return dto;
    }
}
