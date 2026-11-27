package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class PartiesResponseDto {

    private Long id;

    private String uuid;

    private String name;

    private String email;

    private String gender;

    private String address;

    private Integer country;

    private String appearedAs;

    private String postalCode;

    private String countryName;

    private String phoneNumber;

    private Integer age;

}