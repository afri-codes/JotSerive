package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.PartyRole;

import java.util.UUID;

@Entity
@Table(name = "ecms_case_parties")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EcmsCaseParty  extends BaseModel {

    private Long externalId;
    private String name;

    @Enumerated(EnumType.STRING)
    private PartyRole role;

    @ManyToOne
    @JoinColumn(name = "case_id")
    @JsonIgnore
    private EcmsCases ecmsCase;
}