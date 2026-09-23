package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.entities;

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
@Table(name = "court_levels")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Where(clause = " deleted_at is null")
public class CourtLevels extends BaseModel {
    @Id
    private Long id;
    @Column(name = "court_level_id")
    private Long courtLevelId;
    @Column(name = "name", unique = true)
    private String name;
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
