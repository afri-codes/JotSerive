package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentDto {

    @NotBlank(message = "Document name must be provided")
    private String name;

    private String path;

    private String file;

    @NotBlank(message = "File in base64 format must be provided")
    private String fileBase64;

    @NotBlank(message = "Admission code must be provided")
    private String admissionCode;
}
