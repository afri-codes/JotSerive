package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;


import lombok.*;


@Entity
@Table(name = "stakeholder_appeal_tribunals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppealTribunal extends BaseModel {


    @Column(name = "quasi_name", nullable = false, length = 255)
    private String quasiName;

    @Column(name = "case_number", nullable = false, length = 255)
    private String caseNumber;

    @Column(name = "case_year", nullable = false, length = 255)
    private String caseYear;

    @Column(name = "case_reference")
    private String caseReference;

    @Column(name = "posting_status")
    private String postingStatus;

    @Column(name = "is_decided")
    private Boolean isDecided;

    @Column(name = "from_land")
    private Boolean fromLand;

    @Column(name = "ilcmsreference")
    private String ilcmsReference;

    @Column(name = "civil_id")
    private Long civilId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "admission_id",
            foreignKey = @ForeignKey(name = "appeal_tribunals_admission_id_foreign")
    )
    private Admission admission;

}
