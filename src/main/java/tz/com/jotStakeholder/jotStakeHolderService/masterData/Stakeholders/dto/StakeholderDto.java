package tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StakeholderDto {
    private Long id;
    private String name;
    private String regNo;
    private String address;
    private String email;
    private String mobile;
    private String telephone;
    private Long districtId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
