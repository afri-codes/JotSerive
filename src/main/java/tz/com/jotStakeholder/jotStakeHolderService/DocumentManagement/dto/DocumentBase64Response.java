package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DocumentBase64Response {
    private String referenceNumber;
    private String fileName;
    private String base64File;
}
