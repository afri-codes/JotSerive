package tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.Where;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

import java.time.LocalDateTime;

@Entity
@Table(name = "institutions")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Where(clause = " deleted_at is null")
public class Institution extends BaseModel {
    @Column(length = 255)
    private String email;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 255)
    private String phone;

    @Column(name = "physical_address", length = 255)
    private String physicalAddress;

    @Column(name = "postal_address", length = 255)
    private String postalAddress;

    @Column(name = "client_code", nullable = false)
    private Integer clientCode = 1;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
