package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;


@Entity
@Table(name = "stakeholder_application_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationDetail extends BaseModel {


    @Column(name = "enabling_law", columnDefinition = "text")
    private String enablingLaw;

    @Column(name = "oath_particular", columnDefinition = "text")
    private String oathParticular;

    @Column(name = "case_reference", length = 255)
    private String caseReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_id", foreignKey = @ForeignKey(name = "application_details_admission_id_foreign"))
    private Admission admission;

    @Column(name = "civil_id")
    private Long civilId;

    @Column(name = "criminal_id")
    private Long criminalId;

    }