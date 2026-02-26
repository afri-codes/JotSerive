package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ecms_cases", uniqueConstraints = {@UniqueConstraint(columnNames = "case_reference")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EcmsCases extends BaseModel {

    @Column(name = "case_reference", nullable = false)
    private String caseReference;
    private String filingDate;
    private String caseNo;
    private String caseCode;
    private String court;
    private String courtLevel;
    private String caseType;
    private String caseSubtype;
    private LocalDateTime LastSyncedAt;

    @OneToMany(mappedBy = "ecmsCase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EcmsCaseParty> parties = new ArrayList<>();

}