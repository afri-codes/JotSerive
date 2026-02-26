package tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.*;

import java.time.OffsetDateTime;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class PartyDto {

    private Long id;

    private String nin;
    private String gender;
    private Integer age;

    private String entityName;
    private String name;

    private String appearedAs;

    private Long country;
    private Long institutionId;
    private Long profileId;

    private String address;
    private String postcode;
    private String telephone;
    private String email;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}