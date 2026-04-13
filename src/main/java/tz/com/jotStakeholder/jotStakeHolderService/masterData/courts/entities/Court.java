package tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.entities;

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

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "courts")
@Where(clause = " deleted_at is null")
public class Court extends BaseModel {
    @Id
    private Long id;
    @Column(name = "court_id",nullable = false)
    private Long courtId;
    @Column(name = "name",nullable = false)
    private String name;
    @Column(name = "display_name")
    private String displayName;
    @Column(name = "code", nullable = false)
    private String code;
    @Column(name = "sub_sp_code")
    private String subSpCode;
    private Boolean active = true;
    @Column(name = "court_level_id",nullable = true)
    private Integer courtLevelId;
    @Column(name = "zone_id",nullable = true)
    private Integer zoneId;
    @Column(name = "district_id",nullable = true)
    private Integer districtId;
    @Column(name = "ward_id",nullable = true)
    private Integer wardId;
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
