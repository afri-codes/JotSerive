package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.AppearedAs;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Gender;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RespondentDto {

    private String nin;
    private String name;
    private AppearedAs appearedAs;
    private Gender gender;
    private Integer age;
    private String country;
    private String address;
    private String postcode;
    private String mobile;
    private String telephone;
    private String email;
    private UUID stakeholderUuid;
    private UUID institutionUuid;

}
