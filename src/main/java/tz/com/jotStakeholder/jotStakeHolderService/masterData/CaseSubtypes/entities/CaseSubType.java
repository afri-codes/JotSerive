package tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.entities;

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
@Table(name = "case_subtypes")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Where(clause = " deleted_at is null")
public class CaseSubType extends BaseModel {
    @Id
    private Long id;
    @Column(name = "case_subtype_id")
    private Long caseSubtypeId;
    @Column(name = "name", unique = true)
    private String name;
    @Column(name = "case_register_id")
    private Long caseRegisterId;
    @Column(name = "case_type_id")
    private Long caseTypeId;
    @Column(name = "case_category_id")
    private Long caseCategoryId;
    @Column(name = "case_subtype_register_id")
    private Long caseSubtypeRegisterId;
    @Column(name = "code")
    private String code;
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

}
