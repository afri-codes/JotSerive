package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.DocumentType;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "uploads")
public class Upload extends BaseModel {

    @Column(name = "file_name",nullable = false)
    private String fileName;
    @Column(name = "file_type",nullable = false)
    @Enumerated(EnumType.STRING)
    private DocumentType fileType;
    @Column(name = "file_desc")
    private String fileDescription;

}
