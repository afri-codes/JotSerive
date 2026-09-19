package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations.LookExist;


@Entity
@Table(name = "stakeholder_complainants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Complainant extends BaseModel {

    private String nin;

    @Column(nullable = false)
    private String name;

    @Column(name = "appeared_as")
    private String appearedAs;

    private String gender;

    private Integer age;

    private String country;

    private String institution;

    private String address;

    private String postcode;

    private String mobile;

    private String telephone;

    private String email;

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "profile_id", foreignKey = @ForeignKey(name = "complainants_profile_id_foreign"))
//    private Profile profile;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "stakeholder_id", foreignKey = @ForeignKey(name = "complainants_stakeholder_id_foreign"))
//    private Stakeholder stakeholder;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "attorney_id", foreignKey = @ForeignKey(name = "complainants_attorney_id_foreign"))
//    private Attorney attorney;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "institution_id", foreignKey = @ForeignKey(name = "complainants_institution_id_foreign"))
//    private Institution institutionEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_id", foreignKey = @ForeignKey(name = "complainants_admission_id_foreign"))
    private Admission admission;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @Column(columnDefinition = "text")
    private String reason;

    @Column(name = "entity_name")
    private String entityName;



    @Column(name = "is_third_party")
    private Boolean isThirdParty = false;

    @Column(name = "is_litigant")
    private Boolean isLitigant = false;

    @Column(name = "appeal_notice_id")
    @NotNull
    @LookExist(entity = AppealNotice.class, fieldName = "id", message = "Appeal Notice with this ID does not exist")
    private Long appealNoticeId;



}
