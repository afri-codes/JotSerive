package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** A document already uploaded through POST /api/document-upload/base64, referred to by its reference number. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DocumentFileReference {

    @NotBlank(message = "referenceNumber must be provided for each file")
    private String referenceNumber;

    private String name;
}
