package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReplySubmissionDto {

    private String replyContent;
    private Long submissionTypeId;
    private Long exemptionTypeId;
    private String caseReference;
    private Boolean hasCourtFee;
    private String nidaNumber;
    List<ReplyDocumentDto> replyDocuments;

}