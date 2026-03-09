package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class MemoFileUpload {
    @NotBlank
    private String noticeReference;
    List<FileUploadDto> files;
}
