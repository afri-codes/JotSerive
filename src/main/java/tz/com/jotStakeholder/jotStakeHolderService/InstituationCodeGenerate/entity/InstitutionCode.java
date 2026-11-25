package tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.entity;

import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ApiEnvironment;

@Entity
@Table(name = "institution_codes", uniqueConstraints = {
               @UniqueConstraint(
                name = "uk_institution_environment",
                columnNames = {"institution_name", "environment"}
        )
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstitutionCode extends BaseModel {

    @Column(name = "institution_name", nullable = false)
    private String institutionName;

    @Column(name = "institution_abbreviation")
    private String institutionAbbreviation;

    @Column(name = "system_name", nullable = false)
    private String systemName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ApiEnvironment environment;

    @Column(name = "request_id", nullable = false, unique = true)
    private String requestId;

    @Column(name = "api_key", nullable = false, unique = true, length = 69)
    private String apiKey;

    @Column(name = "approved_by", nullable = true)
    private String approvedBy;

    @Column(nullable = false)
    private boolean active = false;

}
