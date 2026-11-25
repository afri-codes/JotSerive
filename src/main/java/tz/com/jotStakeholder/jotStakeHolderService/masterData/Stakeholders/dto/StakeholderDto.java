package tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class StakeholderDto {

    private Long id;

    private String name;

    @JsonProperty("reg_no")
    private String regNo;

    private String address;

    private String email;

    private String mobile;

    private String telephone;

    private Boolean active;

    @JsonProperty("district_id")
    private Long districtId;

    @JsonProperty("created_at")
    private String createdAt;

    @JsonProperty("updated_at")
    private String updatedAt;
}

