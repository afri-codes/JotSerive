package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

@Entity
@Table(name = "stakeholder_appeal_affidavit")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppealAffidavit extends BaseModel {
    @Column(name = "enabling_law")
    private String enablingLaw;

    @Column(name = "facts")
    private String facts;

    @Column(name = "verification")
    private String verification;

    @Column(name = "published")
    private Boolean published = true;

    @Column(name = "notice_reference", unique = true, nullable = false)
    private String noticeReference;

    @Column(name = "sent_by")
    private String sent_by;
}
