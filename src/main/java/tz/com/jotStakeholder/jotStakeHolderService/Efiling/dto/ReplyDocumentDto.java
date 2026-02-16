package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReplyDocumentDto {

    @NotBlank(message = "Document name must be provided")
    private String name;
    @NotBlank(message = "File in base64 format must be provided")
    private String fileBase64;

}