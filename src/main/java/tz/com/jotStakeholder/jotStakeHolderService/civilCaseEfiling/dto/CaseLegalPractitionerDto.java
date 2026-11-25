package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Qualifications;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Representations;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseLegalPractitionerDto {

    private String nidaNumber;
    @NotBlank(message = "Legal practitioner roll number is required")
    private String rollNumber;
    @NotBlank(message = "Legal practitioner full name is required")
    private String fullName;
    private Qualifications qualification;
    @NotNull(message = "Legal practitioner representation is required")
    private Representations representing;
}
