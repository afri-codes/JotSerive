package tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "stakeholders")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Where(clause = " deleted_at is null")
public class Stakeholder extends BaseModel {
    @Column(nullable = false, length = 255)
    private String name;
    @Column(name = "reg_no", length = 255)
    private String regNo;
    private String address;
    @Column(unique = true)
    private String email;
    private String mobile;
    private String telephone;
    private Boolean active = true;
    @Column(name = "district_id")
    private Long districtId;
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;


}
