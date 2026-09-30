package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReplySubmissionEsbDto {
    private String caseReference;
    private String referenceNumber;
    private String replyContent;
    private UUID submissionTypeUuid;
    private String ninNumber;
    private Boolean hasCourtFee;
    private UUID exemptionTypeUuid;
    List<ReplyDocumentDto> replyDocuments;

}
