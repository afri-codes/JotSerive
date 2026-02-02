package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;


import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Qualifications;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Representations;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LegalPractitionerDto {

    private String rollNumber;
    private String fullName;
    private Qualifications qualification;
    private Representations representing;
}
