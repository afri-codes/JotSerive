package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.DocumentBase64Response;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.DocumentUploadRequest;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.DocumentUploadResponse;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities.UploadDocument;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services.DocumentUploadService;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/document-upload")
public class DocumentUploadController {

    private final DocumentUploadService documentUploadService;
    private final ApiResponseUtil apiResponseUtil;

    @Operation(summary = "Upload one or more base64 documents (pdf, doc, docx, jpg or png); each gets its own reference number")
    @PostMapping("/base64")
    public ResponseEntity<?> uploadBase64(@RequestBody @Valid DocumentUploadRequest request) {
        List<DocumentUploadResponse> response = documentUploadService.upload(request).stream()
                .map(document -> new DocumentUploadResponse(document.getReferenceNumber(), downloadName(document)))
                .toList();
        return apiResponseUtil.getResponse(response, ResponseEnum.SUCCESS);
    }

    @Operation(summary = "Download a document by its reference number; inline=true opens it in the browser instead of saving")
    @GetMapping("/{referenceNumber}")
    public ResponseEntity<byte[]> download(@PathVariable String referenceNumber,
                                           @RequestParam(defaultValue = "false") boolean inline) {
        DocumentUploadService.DownloadedDocument downloaded = documentUploadService.download(referenceNumber);
        UploadDocument document = downloaded.document();

        ContentDisposition disposition = (inline ? ContentDisposition.inline() : ContentDisposition.attachment())
                .filename(downloadName(document), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.getMimeType()))
                .contentLength(downloaded.content().length)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(downloaded.content());
    }

    @Operation(summary = "Download a document by its reference number as base64 JSON")
    @GetMapping("/{referenceNumber}/base64")
    public ResponseEntity<?> downloadBase64(@PathVariable String referenceNumber) {
        DocumentUploadService.DownloadedDocument downloaded = documentUploadService.download(referenceNumber);
        UploadDocument document = downloaded.document();

        DocumentBase64Response response = new DocumentBase64Response(
                document.getReferenceNumber(),
                downloadName(document),
                Base64.getEncoder().encodeToString(downloaded.content())
        );
        return apiResponseUtil.getResponse(response, ResponseEnum.SUCCESS);
    }

    /** The name the uploader gave, but always with the extension of the real file type. */
    private String downloadName(UploadDocument document) {
        String originalName = document.getOriginalName();
        return originalName != null && !originalName.isBlank()
                ? stripExtension(originalName) + "." + document.getExtension()
                : document.getFileName();
    }

    private String stripExtension(String name) {
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }
}
