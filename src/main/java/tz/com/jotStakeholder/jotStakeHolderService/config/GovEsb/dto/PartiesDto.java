package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto;

import lombok.Data;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.PartyDto;

import java.util.List;

@Data
public class PartiesDto {
    List<PartyDto> complainants;
    List<PartyDto> respondents;
}
