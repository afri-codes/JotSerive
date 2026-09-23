package tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Where;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

@Entity
@Table(name = "application_types")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Where(clause = " deleted_at is null")
public class ApplicationType extends BaseModel {
    @Column(length = 255)
    private String name;
}
