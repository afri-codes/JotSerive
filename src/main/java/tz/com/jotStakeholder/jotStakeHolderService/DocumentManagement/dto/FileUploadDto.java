package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class FileUploadDto {

    @NotBlank(message = "base64File Must be provided")
    private String base64File;
    @NotBlank(message = "Document name must be provided")
    private String name;

}
