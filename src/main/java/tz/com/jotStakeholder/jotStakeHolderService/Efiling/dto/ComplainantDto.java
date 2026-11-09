package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.AppearedAs;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplainantDto {

    private String institutionName;
    private AppearedAs appearedAs;
    private String address;
    private String postcode;
    private String mobile;
    private String telephone;
    private String email;
    private UUID institutionUuid;
    private UUID stakeholderUuid;

}
