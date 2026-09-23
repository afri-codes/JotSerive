package tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InstitutionDto {
    private Long id;
    private String email;
    private String name;
    private String phone;
    private String physicalAddress;
    private String postalAddress;
    private Integer clientCode = 1;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
