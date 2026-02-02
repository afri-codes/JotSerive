package tz.com.jotStakeholder.jotStakeHolderService.Mapper;



import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ComplainantDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Complainant;

import java.util.List;

public class ComplainantMapper {

    private ComplainantMapper() {}

    public static List<ComplainantDto> toDto(List<Complainant> entities) {
        return entities.stream().map(ComplainantMapper::toDto).toList();
    }

    public static ComplainantDto toDto(Complainant c) {

        ComplainantDto dto = new ComplainantDto();

        return dto;
    }
}
