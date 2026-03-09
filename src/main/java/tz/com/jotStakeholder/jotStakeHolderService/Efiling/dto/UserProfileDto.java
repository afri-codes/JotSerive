package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserProfileDto {
    private Long id;

    private String fullname;

    private String firstname;

    private String lastname;

    private String mobile;

    private String telephone;

    private String address;

    private Long profileId;

}
