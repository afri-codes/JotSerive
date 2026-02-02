package tz.com.jotStakeholder.jotStakeHolderService.Mapper;


import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.LegalPractitionerDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.LegalPractitioner;

import java.util.List;

public class LegalPractitionerMapper {

    private LegalPractitionerMapper() {}

    public static List<LegalPractitionerDto> toDto(List<LegalPractitioner> entities) {
        return entities.stream().map(LegalPractitionerMapper::toDto).toList();
    }

    public static LegalPractitionerDto toDto(LegalPractitioner lp) {

        LegalPractitionerDto dto = new LegalPractitionerDto();

        return dto;
    }
}
