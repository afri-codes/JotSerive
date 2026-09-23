package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.Where;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

import java.time.LocalDateTime;

@Entity
@Table(name = "court_exemptions")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Where(clause = " deleted_at is null")
public class CourtExemption extends BaseModel {
    @Id
    private Long id;
    @Column(name = "court_exemption_id")
    private Long courtExemptionId;
    @Column(name = "name", unique = true)
    private String name;
    @Column(name = "case_register_id")
    private Long caseRegisterId;
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

}
