package tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class StakeholderResponseDto {

    @JsonProperty("stakeholders")
    private List<StakeholderDto> stakeholderDtos;
}