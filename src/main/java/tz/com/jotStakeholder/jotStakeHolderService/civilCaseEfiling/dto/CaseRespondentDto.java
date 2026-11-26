package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.AppearedAs;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Gender;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseRespondentDto {

    private String nin;

    @NotNull
    private String name;
    @NotNull
    private AppearedAs appearedAs;

    @NotNull
    private Gender gender;
    @NotNull
    private Integer age;

    @NotNull
    private String countryName;

    @NotNull
    private String address;

    @NotNull
    private String postcode;
    @Pattern(
            regexp = "^(0|[1-9]\\d{0,2})\\d{8,12}$",
            message = "Phone must start with 0 or country code and contain digits only"
    )
    private String mobile;

    @Pattern(
            regexp = "^(0|[1-9]\\d{0,2})\\d{8,12}$",
            message = "Phone must start with 0 or country code and contain digits only"
    )
    private String telephone;

    @Email
    private String email;
    private UUID stakeholderUuid;
    private UUID institutionUuid;

}
