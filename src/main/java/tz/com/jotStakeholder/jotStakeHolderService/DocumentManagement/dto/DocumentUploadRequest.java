package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DocumentUploadRequest {

    @NotEmpty(message = "At least one file must be provided")
    private List<@Valid DocumentFileDto> files;
}
