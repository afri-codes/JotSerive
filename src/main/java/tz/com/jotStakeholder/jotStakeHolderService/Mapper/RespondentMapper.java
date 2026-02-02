package tz.com.jotStakeholder.jotStakeHolderService.Mapper;


import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.RespondentDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Respondent;

import java.util.List;

public class RespondentMapper {

    private RespondentMapper() {}

    public static List<RespondentDto> toDto(List<Respondent> entities) {
        return entities.stream().map(RespondentMapper::toDto).toList();
    }

    public static RespondentDto toDto(Respondent r) {

        RespondentDto dto = new RespondentDto();
        dto.setName(r.getName());
        dto.setAddress(r.getAddress());

        return dto;
    }
}
