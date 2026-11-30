package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "upload_documents")
public class UploadDocument extends BaseModel {

    @Column(name = "reference_number", nullable = false, unique = true)
    private String referenceNumber;

    @Column(name = "original_name")
    private String originalName;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "file_path", nullable = false)
    private String filePath;

    @Column(name = "mime_type", nullable = false)
    private String mimeType;

    @Column(name = "extension", nullable = false)
    private String extension;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "file_desc")
    private String description;
}
