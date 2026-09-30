package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services;


import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileDownload;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileMetaData;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileUpload;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.MemoFileUpload;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities.Upload;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.DocumentType;

public interface FileService {
    Upload uploadMultipartFile(MultipartFile file, String fileDescription, DocumentType documentType);
    Upload uploadFileBase64(@Valid FileUpload upload);
    Upload memoUploadFileBase64(@Valid MemoFileUpload upload) throws Exception;
    FileMetaData downloadFile(FileDownload fileDownload);
    FileMetaData downloadBase64File(String id);
    Upload getFileById(String id);
    FileMetaData downloadBase64FileByName(String fileName);
    FileMetaData downloadFileByName(String fileName);
    String uploadCivilAttBase64(String esbBody) throws Exception;
    String coaMemoUploadFileBase64(String esbBody) throws Exception;

    String uploadCoaCivilAttBase64(String esbBody) throws Exception;
}
