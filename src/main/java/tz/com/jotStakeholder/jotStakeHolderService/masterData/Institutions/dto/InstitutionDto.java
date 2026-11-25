package tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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

    @JsonProperty("physical_address")
    private String physicalAddress;

    @JsonProperty("postal_address")
    private String postalAddress;

    @JsonProperty("client_code")
    private Long clientCode;

    @JsonProperty("created_at")
    private String createdAt;

    @JsonProperty("updated_at")
    private String updatedAt;
}
