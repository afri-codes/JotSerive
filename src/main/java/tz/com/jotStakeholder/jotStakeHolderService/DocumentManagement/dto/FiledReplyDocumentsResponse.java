package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Data
public class FiledReplyDocumentsResponse {


    private String referenceNumber;
    private String replyContent;
    private LocalDate replyDate;
    private Long submissionTypeId;
    private Long exemptionTypeId;
    private Boolean hasCourtFee;
    private List<FileResponse> files = new ArrayList<>();
}
