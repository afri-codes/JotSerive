package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;


import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppealIntentionDto {

    private Long id;
    private Long intentionReference;
    private LocalDate submissionDate;
    private String particularsNotice;
    private Long caseReference;
    private String intentionNo;
    private String intentionCode;

    private Long caseRegisterId;
    private Long courtId;
    private Long districtId;
    private Long filedById;
}