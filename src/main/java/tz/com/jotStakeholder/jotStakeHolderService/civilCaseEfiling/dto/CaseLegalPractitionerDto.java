package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;


import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Qualifications;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Representations;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseLegalPractitionerDto {

    private String nidaNumber;
    private String rollNumber;
    private String fullName;
    private Qualifications qualification;
    private Representations representing;
}
