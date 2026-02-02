package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseExemptionDto {

//    private Long id;
    private Long exemptionTypeId;
    private String file;
    private String path;
    private String byLawExemption;
//    private Long replySubmissionId;
//    private Long appealReference;
//    private Long admissionId;

}