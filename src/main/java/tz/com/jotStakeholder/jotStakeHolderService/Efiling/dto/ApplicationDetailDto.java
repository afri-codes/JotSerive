package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationDetailDto {

    private Long id;
    private String enablingLaw;
    private String oathParticular;
    private String caseReference;
    private Long admissionId;
    private Long civilId;
    private Long criminalId;

}