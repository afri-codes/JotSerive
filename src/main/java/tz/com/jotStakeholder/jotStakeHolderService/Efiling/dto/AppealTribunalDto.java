package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppealTribunalDto {

    private Long id;
    private String quasiName;
    private String caseNumber;
    private String caseYear;
    private String caseReference;
    private String postingStatus;
    private Boolean isDecided;
    private Boolean fromLand;
    private String ilcmsReference;
    private Long civilId;
    private Long admissionId;
}