package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;

@Entity
@Table(name = "stakeholder_memorandum_appeal", uniqueConstraints = { @UniqueConstraint(columnNames = "notice_reference")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemorandumAppeal extends BaseModel {
    @Column(name = "notice_reference", nullable = false)
    private String noticeReference;

    @Column(name = "ground_appeal")
    private String groundAppeal;

    @Column(name = "prayer")
    private String prayer;

    @Column(name = "verification")
    private String verification;

    @Column(name = "published")
    private Boolean published = true;

    @Column(name = "fee_exemption")
    private Boolean feeExemption;

    @Column(name = "document_number")
    private String documentNumber;

    @Column(name = "case_register_id")
    private Integer caseRegisterId = 1;

    @Column(name = "sent_by")
    private String sentBy;

    @Column(name = "court_id")
    private Long courtId;

    @Column(name = "label")
    @Enumerated(EnumType.STRING)
    private Labels label;
}
