package tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CourtDto {
    private Long id;
    private String name;

    @JsonProperty("display_name")
    private String displayName;

    private String code;

    @JsonProperty("sub_sp_code")
    private String subSpCode;

    private Boolean active;

    @JsonProperty("court_level_id")
    private Integer courtLevelId;

    @JsonProperty("zone_id")
    private Integer zoneId;

    @JsonProperty("district_id")
    private Integer districtId;

    @JsonProperty("ward_id")
    private Integer wardId;

}
