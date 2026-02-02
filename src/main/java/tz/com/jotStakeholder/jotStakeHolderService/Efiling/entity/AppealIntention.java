package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "appeal_intentions", uniqueConstraints = {@UniqueConstraint(name = "appeal_intentions_notice_reference_unique",
                        columnNames = "intention_reference")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppealIntention extends BaseModel {


    @Column(name = "intention_reference", nullable = false)
    private Long intentionReference;

    @Column(name = "submission_date", nullable = false)
    private LocalDate submissionDate;

    @Column(name = "particulars_notice", columnDefinition = "text")
    private String particularsNotice;

    @Column(name = "case_reference")
    private Long caseReference;

    @Column(name = "intention_no", length = 255)
    private String intentionNo;

    @Column(name = "intention_code", length = 255)
    private String intentionCode;

    /* ================= RELATIONSHIPS ================= */

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(
//            name = "case_register_id",
//            foreignKey = @ForeignKey(name = "appeal_intentions_case_register_id_foreign")
//    )
//    private CaseRegister caseRegister;

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(
//            name = "court_id",
//            foreignKey = @ForeignKey(name = "appeal_intentions_court_id_foreign")
//    )
//    private Court court;



//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(
//            name = "filed_by",
//            foreignKey = @ForeignKey(name = "appeal_intentions_filed_by_foreign")
//    )
//    private Profile filedBy;

    /* ================= AUDIT ================= */


}
