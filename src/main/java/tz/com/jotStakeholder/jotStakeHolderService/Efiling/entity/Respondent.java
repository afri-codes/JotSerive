package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations.LookExist;

@Entity
@Table(name = "stakeholder_respondents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Respondent extends BaseModel {

    @Column(length = 255)
    private String nin;

    @Column(nullable = false)
    private String name;

    @Column(name = "appeared_as", length = 255)
    private String appearedAs;

    @Column(length = 255)
    private String gender;

    private Integer age;

    @Column(length = 255)
    private String country;

    @Column(length = 255)
    private String institution;

    @Column(length = 255)
    private String address;

    @Column(length = 255)
    private String postcode;

    @Column(length = 255)
    private String mobile;

    @Column(length = 255)
    private String telephone;

    @Column(length = 255)
    private String email;

    /* ================= RELATIONSHIPS ================= */

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "profile_id",
//            foreignKey = @ForeignKey(name = "respondents_profile_id_foreign"))
//    private Profile profile;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "stakeholder_id",
//            foreignKey = @ForeignKey(name = "respondents_stakeholder_id_foreign"))
//    private Stakeholder stakeholder;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "attorney_id",
//            foreignKey = @ForeignKey(name = "respondents_attorney_id_foreign"))
//    private Attorney attorney;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "institution_id",
//            foreignKey = @ForeignKey(name = "respondents_institution_id_foreign"))
//    private Institution institutionEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_id",
            foreignKey = @ForeignKey(name = "respondents_admission_id_foreign"))
    private Admission admission;

    /* ================= FLAGS & METADATA ================= */

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @Column(columnDefinition = "text")
    private String reason;

    @Column(name = "entity_name", length = 255)
    private String entityName;


    @Column(name = "is_third_party")
    private Boolean isThirdParty = false;

//    @NotNull
//    @Column(name = "appeal_notice_id")
//    @LookExist(entity = AppealNotice.class, fieldName = "id", message = "Appeal Notice with this ID does not exist")
//    private Long appealNoticeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appeal_notice_id",
            foreignKey = @ForeignKey(name = "respondents_appeal_notice_id_foreign"))
    private AppealNotice appealNotice;

}
