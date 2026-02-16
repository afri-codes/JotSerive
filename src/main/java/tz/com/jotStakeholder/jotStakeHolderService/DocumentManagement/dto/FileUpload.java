package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class FileUpload {

//    @NotBlank(message = "base64File Must be provided")
//    private String base64File;
    @NotBlank
    private String caseCode;

//    @NotBlank(message = "Document name must be provided")
//    private String name;

    List<FileUploadDto> files;
}
