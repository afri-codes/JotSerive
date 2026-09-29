package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

@Entity
@Table(name = "stakeholder_legal_practitioners")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LegalPractitioner extends BaseModel {


    @Column(nullable = false, length = 255)
    private String fullname;

    @Column(length = 255)
    private String firm;

    @Column(length = 255)
    private String qualification;

    @Column(name = "position", nullable = false, length = 255)
    private String position;

    @Column(nullable = false, length = 255)
    private String representing;

    @Column(nullable = false)
    private Boolean status = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_id", foreignKey = @ForeignKey(name = "legal_practitioners_admission_id_foreign"))
    private Admission admission;

    @Column(name = "appeal_intention_id")
    private Long appealIntentionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appeal_notice_id", foreignKey = @ForeignKey(name = "legal_practitioners_appeal_notice_id_foreign"))
    private AppealNotice appealNotice;

    private String rollNumber;


}
