package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.DocumentFileDto;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.DocumentUploadRequest;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities.UploadDocument;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.repositories.UploadDocumentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.config.DocumentTypeFolderConfig;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentUploadService {

    private static final String DOCX_MIME = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    private static final String DOC_MIME = "application/msword";

    // mime type -> extension
    private static final Map<String, String> ALLOWED_MIMES = Map.of(
            "application/pdf", "pdf",
            DOC_MIME, "doc",
            DOCX_MIME, "docx",
            "image/jpeg", "jpg",
            "image/png", "png"
    );

    private static final String UPLOAD_PATH_KEY = "UPLOAD_DOCUMENT";
    private static final String REFERENCE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final DateTimeFormatter REFERENCE_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final UploadDocumentRepository uploadDocumentRepository;
    private final DocumentTypeFolderConfig documentTypeFolderConfig;
    private final DocumentStorage storage;
    private final Tika tika = new Tika();
    private final SecureRandom random = new SecureRandom();

    @Value("${document-upload.max-files:10}")
    private int maxFiles;

    /**
     * Uploads every file in the request, or none of them: all files are checked before anything is
     * stored, and stored files are removed again if saving the records fails.
     */
    @Transactional
    public List<UploadDocument> upload(DocumentUploadRequest request) {
        List<DocumentFileDto> files = request.getFiles();
        if (files.size() > maxFiles) {
            throw new JotException("You can upload at most " + maxFiles + " files per request (received " + files.size() + ").",
                    ResponseEnum.VALIDATION_ERROR);
        }

        // 1. Decode and check the type of every file first, so one bad file rejects the whole request
        List<PreparedFile> prepared = new ArrayList<>();
        for (int i = 0; i < files.size(); i++) {
            DocumentFileDto file = files.get(i);
            String label = "File " + (i + 1) + (file.getName() != null ? " (" + file.getName() + ")" : "");
            try {
                byte[] binary = decodeBase64(file.getBase64File());
                String mime = detectMime(binary);
                if (!ALLOWED_MIMES.containsKey(mime)) {
                    throw new JotException("The file must be a pdf, doc, docx, jpg or png (detected: " + mime + ").");
                }
                prepared.add(new PreparedFile(file, binary, mime, ALLOWED_MIMES.get(mime)));
            } catch (JotException e) {
                throw new JotException(label + ": " + e.getMessage(), ResponseEnum.VALIDATION_ERROR);
            }
        }

        // 2. Give each file its own reference number and stored name
        String directory = getFolder();
        Set<String> usedReferences = new HashSet<>();
        List<UploadDocument> documents = new ArrayList<>();
        for (PreparedFile p : prepared) {
            String referenceNumber = generateReferenceNumber(p.mime(), usedReferences);
            String fileName = referenceNumber + "." + p.extension();

            UploadDocument document = new UploadDocument();
            document.setReferenceNumber(referenceNumber);
            document.setOriginalName(p.file().getName());
            document.setFileName(fileName);
            document.setFilePath(directory + "/" + fileName);
            document.setMimeType(p.mime());
            document.setExtension(p.extension());
            document.setFileSize((long) p.binary().length);
            document.setDescription(p.file().getDescription());
            document.setCreatedBy("SYSTEM");
            document.setCreatedAt(LocalDateTime.now());
            documents.add(document);
        }

        // 3. Store all files in one SFTP session, then save the records
        LinkedHashMap<String, byte[]> toStore = new LinkedHashMap<>();
        for (int i = 0; i < documents.size(); i++) {
            toStore.put(documents.get(i).getFilePath(), prepared.get(i).binary());
        }
        storage.storeAll(directory, toStore);
        try {
            return uploadDocumentRepository.saveAllAndFlush(documents);
        } catch (RuntimeException e) {
            log.error("Saving upload records failed, removing stored files", e);
            storage.removeAll(toStore.keySet());
            throw e;
        }
    }

    private record PreparedFile(DocumentFileDto file, byte[] binary, String mime, String extension) {}

    /** Loads a document's metadata and its bytes from SFTP by reference number. */
    public DownloadedDocument download(String referenceNumber) {
        UploadDocument document = uploadDocumentRepository.findByReferenceNumber(referenceNumber)
                .filter(d -> d.getDeletedAt() == null)
                .orElseThrow(() -> new JotException("Document with reference " + referenceNumber + " not found",
                        ResponseEnum.NOT_FOUND));

        byte[] content = storage.read(document.getFilePath());

        return new DownloadedDocument(document, content);
    }

    public record DownloadedDocument(UploadDocument document, byte[] content) {}

    private byte[] decodeBase64(String base64File) {
        String data = base64File.trim();
        // Accept data URIs such as "data:application/pdf;base64,JVBERi0..."
        int comma = data.indexOf(',');
        if (data.startsWith("data:") && comma > 0) {
            data = data.substring(comma + 1);
        }

        byte[] binary;
        try {
            binary = Base64.getMimeDecoder().decode(data);
        } catch (IllegalArgumentException e) {
            throw new JotException("The file is not valid base64.");
        }

        if (binary.length == 0) {
            throw new JotException("The file is empty.");
        }
        return binary;
    }

    /**
     * Detects the mime type from the file content, not from its name. tika-core reports Word files
     * as generic Office containers, so those are narrowed down to doc / docx here.
     */
    private String detectMime(byte[] binary) {
        String mime = tika.detect(binary);

        switch (mime) {
            case "application/x-tika-ooxml", "application/zip" -> {
                if (zipContains(binary, "word/document.xml")) {
                    return DOCX_MIME;
                }
            }
            case "application/x-tika-msoffice" -> {
                // OLE2 stream names are stored as UTF-16LE; Word files have a "WordDocument" stream
                if (contains(binary, "WordDocument".getBytes(StandardCharsets.UTF_16LE))) {
                    return DOC_MIME;
                }
            }
            default -> {
                return mime;
            }
        }
        return mime;
    }

    private boolean zipContains(byte[] binary, String entryName) {
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(binary))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entryName.equals(entry.getName())) {
                    return true;
                }
            }
        } catch (IOException e) {
            log.warn("Could not read uploaded file as zip: {}", e.getMessage());
        }
        return false;
    }

    private boolean contains(byte[] data, byte[] pattern) {
        outer:
        for (int i = 0; i <= data.length - pattern.length; i++) {
            for (int j = 0; j < pattern.length; j++) {
                if (data[i + j] != pattern[j]) {
                    continue outer;
                }
            }
            return true;
        }
        return false;
    }

    /** IMG-yyyyMMdd-XXXXXXXX for images, DOC-yyyyMMdd-XXXXXXXX otherwise; retried until unused. */
    private String generateReferenceNumber(String mime, Set<String> usedReferences) {
        String prefix = mime.startsWith("image/") ? "IMG" : "DOC";
        String reference;

        do {
            reference = prefix + "-" + LocalDate.now().format(REFERENCE_DATE) + "-" + randomString(8);
        } while (usedReferences.contains(reference) || uploadDocumentRepository.existsByReferenceNumber(reference));

        usedReferences.add(reference);
        return reference;
    }

    private String randomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(REFERENCE_CHARS.charAt(random.nextInt(REFERENCE_CHARS.length())));
        }
        return sb.toString();
    }

    private String getFolder() {
        Map<String, String> paths = documentTypeFolderConfig.getPaths();
        if (paths == null || paths.isEmpty()) {
            throw new JotException("Upload paths not configured");
        }
        String path = paths.getOrDefault(UPLOAD_PATH_KEY, paths.get("DEFAULT"));
        if (path == null) {
            throw new JotException("Destination folder for " + UPLOAD_PATH_KEY + " is not configured");
        }
        // Relative to the storage root; the storage adds file.upload-dir (local) or the SFTP base dir
        return path;
    }
}
