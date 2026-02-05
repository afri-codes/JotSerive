package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;


import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReplySubmissionDto {

    private LocalDate replyDate;
    private String replyContent;
    private Long submissionTypeId;
    private Long exemptionTypeId;
    private Long sentById;
    private String caseReference;
    private Boolean hasCourtFee;
    private Boolean status;
    private Long admissionId;
    private Long caseRegisterId;
    private Long courtId;
    private String documentNumber;
    private String reason;
    private Boolean active;
    private Long invoicesId;
    private Boolean isOldDocument;
    private List<ReplyDocumentDto> replyDocuments;
}