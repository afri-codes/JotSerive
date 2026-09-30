package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Data
public class FiledReplyDocumentsResponse {


    private String referenceNumber;
    private String replyContent;
    private LocalDate replyDate;
    private Long submissionTypeId;
    private UUID submissionTypeUuid;
    private Long exemptionTypeId;
    private UUID exemptionTypeUuid;
    private Boolean hasCourtFee;
    private List<FileResponse> files = new ArrayList<>();
}
