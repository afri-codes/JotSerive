package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppealDetailDto {

    private Long id;
    private String reason;
    private String caseReference;
    private Long admissionId;
    private Long criminalId;
    private Long civilId;
    private Boolean isInterlocutory;
}