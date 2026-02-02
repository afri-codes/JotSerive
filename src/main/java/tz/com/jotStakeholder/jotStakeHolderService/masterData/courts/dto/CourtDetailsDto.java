package tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourtDetailsDto {

    private Long courtId;
    private String courtName;
    private String courtCode;
    private String zoneName;
    private String courtLevelName;
    private String districtName;
    private String wardName;

    public CourtDetailsDto(Long courtId, String courtName, String courtCode,
                           String zoneName, String courtLevelName,
                           String districtName, String wardName) {
        this.courtId = courtId;
        this.courtName = courtName;
        this.courtCode = courtCode;
        this.zoneName = zoneName;
        this.courtLevelName = courtLevelName;
        this.districtName = districtName;
        this.wardName = wardName;
    }
}
