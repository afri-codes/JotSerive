package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DocumentUploadResponse {
    private String referenceNumber;
    private String fileName;
}
