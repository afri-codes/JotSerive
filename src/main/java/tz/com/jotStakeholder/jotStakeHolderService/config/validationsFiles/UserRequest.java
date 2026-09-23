package tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Gender;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations.*;

@Data
@ConditionalNotNull(
        fieldName = "reason",
        dependsOn = "status",
        dependsOnValue = "REJECTED"
)
public class UserRequest {

    @NotBlank
    private String fullName;

//    @Email
//    @UniqueField(
//            entity = User.class,
//            fieldName = "email"
//    )
//    private String email;

    @StrongPassword(min = 8)
    private String password;
//
//    @NotNull
//    @LookExist(
//            entity = User.class,
//            fieldName = "id"
//    )
//    private Long managerId;

    @EnumValue(enumClass = Gender.class)
    private String gender;

    private String status;

    private String reason;
}