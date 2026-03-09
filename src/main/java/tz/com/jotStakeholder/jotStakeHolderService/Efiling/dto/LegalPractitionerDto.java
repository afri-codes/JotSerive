package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;


import lombok.*;
import org.apache.kafka.common.protocol.types.Field;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Qualifications;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Representations;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LegalPractitionerDto {

    private String nidaNumber;
    private String rollNumber;
    private String fullName;
    private Qualifications qualification;
    private Representations representing;
}
