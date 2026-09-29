package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileDownload;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileMetaData;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileUpload;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.MemoFileUpload;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities.Upload;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services.FileService;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.DocumentType;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.io.ByteArrayInputStream;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/file-upload")

public class FileController {
    private final FileService fileService;
    private final ApiResponseUtil apiResponseUtil;

//    @PostMapping("/uploads")
//    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file, @RequestParam("documentType") DocumentType documentType, @RequestParam("description") String description
//    ) {
//        Upload uploadedFile = fileService.uploadMultipartFile(file, description, documentType);
//        return apiResponseUtil.getResponse(uploadedFile, ResponseEnum.SUCCESS);
//    }

//    @PostMapping("/uploads/base64/multipart")
//    public ResponseEntity<?> uploadFileBase64Multipart(FileUpload fileUpload) {
//        try {
//            Upload uploadedFile = fileService.uploadFileBase64(fileUpload);
//            return apiResponseUtil.getResponse(uploadedFile, ResponseEnum.SUCCESS);
//        } catch (Exception e) {
//            throw new JotException(e.getMessage());
//        }
//    }

    @PostMapping("/case/uploads/base64")
    public ResponseEntity<?> uploadFileBase64(@RequestBody  @Valid FileUpload fileUpload) {
        try {
            Upload uploadedFile = fileService.uploadFileBase64(fileUpload);
            return apiResponseUtil.getResponse(uploadedFile, ResponseEnum.SUCCESS);
        } catch (Exception e) {
            throw new JotException(e.getMessage());
        }
    }

    @Operation(summary = "Upload civil attachments via esb")
    @PostMapping("/civil/attachments/base64")
    public String uploadCivilAttachmentFileBase64(@RequestBody  String esbBody) {
        try {
            return fileService.uploadCivilAttBase64(esbBody);
        } catch (Exception e) {
            throw new JotException(e.getMessage());
        }
    }

    @Operation(summary = "Upload coa civil attachments via esb")
    @PostMapping("/coa/civil/attachments/base64")
    public String uploadCoaCivilAttachmentFileBase64(@RequestBody  String esbBody) {
        try {
            return fileService.uploadCoaCivilAttBase64(esbBody);
        } catch (Exception e) {
            throw new JotException(e.getMessage());
        }
    }

    @PostMapping("/memorandum/uploads/base64")
    public ResponseEntity<?> memoUploadFileBase64(@RequestBody  @Valid MemoFileUpload memoFileUpload) {
        try {
            Upload uploadedFile = fileService.memoUploadFileBase64(memoFileUpload);
            return apiResponseUtil.getResponse(uploadedFile, ResponseEnum.SUCCESS);
        } catch (Exception e) {
            throw new JotException(e.getMessage());
        }
    }

    @Operation(summary = "Upload coa civil memorandum via esb")
    @PostMapping("/coa/memorandum/uploads/base64")
    public String coaMemoUploadFileBase64(@RequestBody  String esbBody) {
        try {
            return fileService.coaMemoUploadFileBase64(esbBody);
        } catch (Exception e) {
            throw new JotException(e.getMessage());
        }
    }

//    @GetMapping("/download/file")
//    public ResponseEntity<InputStreamResource> downloadFile(@RequestBody  @Valid FileDownload upload) {
//        try {
//            FileMetaData fileMetaData = fileService.downloadFile(upload);
//
//            if (fileMetaData.getBytes() != null) {
//                HttpHeaders headers = new HttpHeaders();
//                headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileMetaData.getFileName());
//                headers.setContentType(MediaType.parseMediaType(fileMetaData.getContentType()));  // Set correct Content-Type
//
//                return new ResponseEntity<>(new InputStreamResource(new ByteArrayInputStream(fileMetaData.getBytes())), headers, HttpStatus.OK);
//            }
//            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//        } catch (Exception e) {
//            throw new JotException(e.getMessage());
//        }
//    }
//
//    @GetMapping("/download/base64/{id}")
//    public ResponseEntity<?> downloadBase64File(@PathVariable String id) {
//        FileMetaData fileMetaData = fileService.downloadBase64File(id);
//        return apiResponseUtil.getResponse(fileMetaData);
//
//    }
//
//
//    @GetMapping("/download/base64/names/{fileName}")
//    public ResponseEntity<?> downloadBase64FileByName(@PathVariable String fileName) {
//        FileMetaData fileMetaData = fileService.downloadBase64FileByName(fileName);
//        return apiResponseUtil.getResponse(fileMetaData);
//
//    }
//
//    @GetMapping("/download/names/{fileName}")
//    public ResponseEntity<InputStreamResource> downloadFileByName(@PathVariable String fileName) {
//        try {
//            FileMetaData fileMetaData = fileService.downloadFileByName(fileName);
//            if (fileMetaData.getBytes() != null) {
//                HttpHeaders headers = new HttpHeaders();
//                headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileMetaData.getFileName());
//                headers.setContentType(MediaType.parseMediaType(fileMetaData.getContentType()));  // Set correct Content-Type
//
//                return new ResponseEntity<>(new InputStreamResource(new ByteArrayInputStream(fileMetaData.getBytes())), headers, HttpStatus.OK);
//            }
//            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//        } catch (Exception e) {
//            throw new JotException(e.getMessage());
//        }
//    }



}
