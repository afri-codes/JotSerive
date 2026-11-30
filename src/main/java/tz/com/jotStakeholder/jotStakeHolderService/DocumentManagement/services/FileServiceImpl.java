package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities.Upload;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.repositories.UploadRepository;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services.utils.Utils;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.AppealNotice;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Documents;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.MemorandumAppeal;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionDocumentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AppealNoticeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.MemorandumAppealRepository;
import tz.com.jotStakeholder.jotStakeHolderService.config.DocumentTypeFolderConfig;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.EsbRequestService;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto.VerifiedEsbRequestDto;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.DocumentType;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.CaseFiledProducer;

import java.io.*;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;


@Service
@RequiredArgsConstructor
@Slf4j
public class FileServiceImpl implements FileService {
    private final UploadRepository uploadRepository;
    private final DocumentTypeFolderConfig documentTypeFolderConfig;
    private final AdmissionRepository admissionRepository;
    @Value("${file.upload-dir}")
    private String uploadDir;
    private static final Map<String, String> mimeTypesMap = new HashMap<>();
    private static final Map<String, String> fileExtenstionsMap = new HashMap<>();
    private final AdmissionDocumentRepository admissionDocumentRepository;
    private final CaseFiledProducer caseFiledProducer;
    private final MemorandumAppealRepository memorandumAppealRepository;
    private final DocumentStorage storage;
    private final GovEsbHelper5 govEsbHelper;
    private final EsbRequestService esbRequestService;
    private final AppealNoticeRepository appealNoticeRepository;

    static {
        mimeTypesMap.put("pdf", "application/pdf");
        mimeTypesMap.put("png", "image/png");
        mimeTypesMap.put("jpg", "image/jpeg");
        mimeTypesMap.put("jpeg", "image/jpeg");
        mimeTypesMap.put("txt", "text/plain");
        fileExtenstionsMap.put("application/pdf", "pdf");
        fileExtenstionsMap.put("image/png", "png");
        fileExtenstionsMap.put("image/jpeg", "jpeg");
        fileExtenstionsMap.put("image/jpg", "jpeg");
        fileExtenstionsMap.put("text/plain", "txt");
    }

    @Override
    @Transactional
    public Upload uploadFileBase64(FileUpload fileUpload) {

        Optional<Admission> admissionOpt =
                admissionRepository.findByUuid(UUID.fromString(fileUpload.getCaseCode()));

        if (admissionOpt.isEmpty()) {
            throw new JotException("Admission with Code " + fileUpload.getCaseCode() + " not found");
        }

        Admission admission = admissionOpt.get();

        if (admission.getLabel() != Labels.DRAFT) {
            throw new JotException("Admission with Code " + fileUpload.getCaseCode() + " documents already filed");
        }

        if (fileUpload.getFiles() == null || fileUpload.getFiles().isEmpty()) {
            throw new JotException("No files provided");
        }

        Upload lastUpload = null;
        List<FileResponse> uploadedFiles = new ArrayList<>();

        for (FileUploadDto f : fileUpload.getFiles()) {

            if (f.getBase64File() == null) {
                continue;
            }

            byte[] data;
            try {
                data = Base64.getDecoder().decode(f.getBase64File());
            } catch (IllegalArgumentException ex) {
                throw new JotException("Invalid Base64 for file: " + f.getName());
            }

            String savedFileName =
                    saveFileToDisks(data, DocumentType.ADMISSION_DOCUMENT, admission);
            log.info("Saved file name: {}", savedFileName);

            Upload upload = new Upload();
            upload.setFileName(savedFileName);
            upload.setFileType(DocumentType.ADMISSION_DOCUMENT);
            upload.setCreatedBy("SYSTEM");
            upload.setCreatedAt(LocalDateTime.now());

            lastUpload = uploadRepository.save(upload);

            Documents documents = new Documents();
            documents.setAdmission(admission);
            documents.setName(f.getName());
            documents.setPath("documents/" + savedFileName);
            documents.setFile(savedFileName);
            documents.setCreatedBy("SYSTEM");

            admissionDocumentRepository.save(documents);

            FileResponse fr = new FileResponse();
            fr.setFileName(f.getName());
            fr.setFile(savedFileName);
            fr.setFilePath("documents/" + savedFileName);

            uploadedFiles.add(fr);
        }

        admission.setLabel(Labels.NEW);
        admissionRepository.save(admission);

        FiledDocumentsResponse response = new FiledDocumentsResponse();
        response.setReferenceNumber(admission.getReferenceNumber());
        response.setFiles(uploadedFiles);
        caseFiledProducer.sendAdmissionDocuments(response);

        return lastUpload;
    }

    @Override
    public Upload memoUploadFileBase64(MemoFileUpload upload) throws Exception {

        Optional<MemorandumAppeal> memorandumAppealOpt =
                memorandumAppealRepository.findByNoticeReference(upload.getNoticeReference());

        if (memorandumAppealOpt.isEmpty()) {
            throw new JotException("Memorandum with Notice Reference " + upload.getNoticeReference() + " not found");
        }

        MemorandumAppeal memoAppeal = memorandumAppealOpt.get();

        if (memoAppeal.getLabel() != Labels.DRAFT) {
            throw new JotException("Memorandum with notice reference " + upload.getNoticeReference() + " documents already filed");
        }

        if (upload.getFiles() == null || upload.getFiles().isEmpty()) {
            throw new JotException("No files provided");
        }

        Upload lastUpload = null;
        List<FileResponse> uploadedFiles = new ArrayList<>();

        for (FileUploadDto f : upload.getFiles()) {

            if (f.getBase64File() == null) {
                continue;
            }

            byte[] data;
            try {
                data = Base64.getDecoder().decode(f.getBase64File());
            } catch (IllegalArgumentException ex) {
                throw new JotException("Invalid Base64 for file: " + f.getName());
            }

            String savedFileName =
                    genericSaveFileToDisks(data, DocumentType.ADMISSION_DOCUMENT, upload.getNoticeReference());

            Upload memoUpload = new Upload();
            memoUpload.setFileName(savedFileName);
            memoUpload.setFileType(DocumentType.ADMISSION_DOCUMENT);
            memoUpload.setCreatedBy("SYSTEM");
            memoUpload.setCreatedAt(LocalDateTime.now());

            lastUpload = uploadRepository.save(memoUpload);

            Documents documents = new Documents();
            documents.setMemorandumAppeal(memoAppeal);
            documents.setName(f.getName());
            documents.setPath("documents/" + savedFileName);
            documents.setFile(savedFileName);
            documents.setCreatedBy("SYSTEM");

            admissionDocumentRepository.save(documents);

            FileResponse fr = new FileResponse();
            fr.setFileName(f.getName());
            fr.setFile(savedFileName);
            fr.setFilePath("documents/" + savedFileName);

            uploadedFiles.add(fr);
        }

        memoAppeal.setLabel(Labels.NEW);
        memorandumAppealRepository.save(memoAppeal);

        FiledDocumentsResponse response = new FiledDocumentsResponse();
        response.setReferenceNumber(upload.getNoticeReference());
        response.setFiles(uploadedFiles);
        caseFiledProducer.sendMemorandumAppealDocuments(response);

        return lastUpload;

    }



    private String saveFileToDisks(byte[] data, DocumentType documentType, Admission admission) {
        String extension = fileExtenstionsMap.getOrDefault(new Tika().detect(data), "pdf");
        return storeFile(data, documentType, Utils.generateUniqueFileNames(extension, admission));
    }

    private String saveFileToDisksCoa(byte[] data, DocumentType documentType, AppealNotice notice) {
        String extension = fileExtenstionsMap.getOrDefault(new Tika().detect(data), "pdf");
        return storeFile(data, documentType, Utils.generateUniqueCoaFileNames(extension, notice));
    }

    private String genericSaveFileToDisks(byte[] data, DocumentType documentType, String reference) {
        String extension = fileExtenstionsMap.getOrDefault(new Tika().detect(data), "pdf");
        return storeFile(data, documentType, Utils.genericGenerateUniqueFileNames(extension, reference));
    }

    /**
     * Saves one file in the folder for its document type, on SFTP or local disk depending on
     * sftp.storage-status, and returns the saved file name.
     */
    private String storeFile(byte[] data, DocumentType documentType, String savedFileName) {
        String directory = getFolder(documentType);
        LinkedHashMap<String, byte[]> file = new LinkedHashMap<>();
        file.put(directory + "/" + savedFileName, data);
        storage.storeAll(directory, file);
        log.info("File saved successfully: {}", savedFileName);
        return savedFileName;
    }


    @Override
    public FileMetaData downloadFile(FileDownload fileDownload) {
        Upload upload = getFileById(fileDownload.getFileId());
        if (upload == null) throw new JotException("Could not find specified file for download");
        return doDownLoad(upload, fileDownload);
    }

    @Override
    public FileMetaData downloadFileByName(String fileName) {
        Upload upload = getFileByName(fileName);
        if (upload == null) throw new JotException("Could not find specified file for download");
        return doDownLoad(upload, null);
    }

    @Override
    public String uploadCivilAttBase64(String esbBody) throws Exception {
        try {
            log.info("Request body: {}", esbBody);
            String verifyingBody =
                    govEsbHelper.verifyThenReturnData(esbBody, "json");

            log.info("verification here : {}", verifyingBody);

            if (verifyingBody == null || verifyingBody.isBlank()) {
                return govEsbHelper.failureResponse(
                        null,
                        "Signature verification has failed!!",
                        "json"
                );
            }

            log.info("The verified body is JSON to json {}", verifyingBody);
            JsonMapper jsonMapper = new JsonMapper();
            JsonNode esbDataNode = jsonMapper.readTree(verifyingBody);
            JsonNode esbBodyNode = esbDataNode.get("esbBody");
            // Mapping FileUpload with esbBody to get details
            FileUpload fileUpload =
                    jsonMapper.treeToValue(
                            esbBodyNode,
                            FileUpload.class
                    );

            Optional<Admission> admissionOpt =
                    admissionRepository.findByUuid(UUID.fromString(fileUpload.getCaseCode()));

            if (admissionOpt.isEmpty()) {
                return govEsbHelper.failureResponse(
                        null,
                        "Admission with Code " + fileUpload.getCaseCode() + " not found",
                        "json"
                );
            }

            Admission admission = admissionOpt.get();

            if (admission.getLabel() != Labels.DRAFT) {
                return govEsbHelper.failureResponse(
                        null,
                        "Admission with Code " + fileUpload.getCaseCode() + " documents already filed",
                        "json"
                );
            }

            if (fileUpload.getFiles() == null || fileUpload.getFiles().isEmpty()) {
                return govEsbHelper.failureResponse(
                        null,
                        "No files provided",
                        "json"
                );
            }

            Upload lastUpload = null;
            List<FileResponse> uploadedFiles = new ArrayList<>();
            for (FileUploadDto f : fileUpload.getFiles()) {

                if (f.getBase64File() == null) {
                    continue;
                }

                byte[] data;
                try {
                    data = Base64.getDecoder().decode(f.getBase64File());
                } catch (IllegalArgumentException ex) {
                    return govEsbHelper.failureResponse(
                            null,
                            "Invalid Base64 for file: " + f.getName(),
                            "json"
                    );
                }

                String savedFileName =
                        saveFileToDisks(data, DocumentType.ADMISSION_DOCUMENT, admission);
                log.info("Saved file name: {}", savedFileName);

                Upload upload = new Upload();
                upload.setFileName(savedFileName);
                upload.setFileType(DocumentType.ADMISSION_DOCUMENT);
                upload.setCreatedBy("SYSTEM");
                upload.setCreatedAt(LocalDateTime.now());

                lastUpload = uploadRepository.save(upload);

                Documents documents = new Documents();
                documents.setAdmission(admission);
                documents.setName(f.getName());
                documents.setPath("documents/" + savedFileName);
                documents.setFile(savedFileName);
                documents.setCreatedBy("SYSTEM");

                admissionDocumentRepository.save(documents);

                FileResponse fr = new FileResponse();
                fr.setFileName(f.getName());
                fr.setFile(savedFileName);
                fr.setFilePath("documents/" + savedFileName);

                uploadedFiles.add(fr);
            }

            admission.setReferenceNumber(fileUpload.getReferenceNumber());
            admission.setLabel(Labels.NEW);
            admissionRepository.save(admission);

            FiledDocumentsResponse response = new FiledDocumentsResponse();
            response.setReferenceNumber(admission.getReferenceNumber());
            response.setFiles(uploadedFiles);

            caseFiledProducer.sendAdmissionDocuments(response);

            // create a response body to send to producer
            ObjectNode data = jsonMapper.createObjectNode();
            data.put("caseCode", fileUpload.getCaseCode());
            data.put("message", "Success");
            ObjectNode body = jsonMapper.createObjectNode();
            body.set("data", data);
            String esbResponse = jsonMapper.writeValueAsString(body);
            return govEsbHelper.successResponse(esbResponse, "json");
        } catch (Exception e) {
            return govEsbHelper.failureResponse(null, "Error filing civil attachment: " + e.getMessage(), "json");
        }
    }

    @Override
    public String coaMemoUploadFileBase64(String esbBody) throws Exception {
        try {

            VerifiedEsbRequestDto verifiedEsbRequestDto = esbRequestService.verify(esbBody);
            JsonNode esbBodyNode = verifiedEsbRequestDto.getEsbBody();
            JsonMapper jsonMapper = new JsonMapper();
            MemoFileUpload upload =
                    jsonMapper.treeToValue(
                            esbBodyNode,
                            MemoFileUpload.class
                    );

            Optional<MemorandumAppeal> memorandumAppealOpt =
                    memorandumAppealRepository.findByNoticeReference(upload.getNoticeReference());

            if (memorandumAppealOpt.isEmpty()) {
                return govEsbHelper.failureResponse(null,"Memorandum with Notice Reference " + upload.getNoticeReference() + " not found","json");
            }

            MemorandumAppeal memoAppeal = memorandumAppealOpt.get();

            if (memoAppeal.getLabel() != Labels.DRAFT) {
                return govEsbHelper.failureResponse(null,"Memorandum with notice reference " + upload.getNoticeReference() + " documents already filed","json");
            }

            if (upload.getFiles() == null || upload.getFiles().isEmpty()) {
                return govEsbHelper.failureResponse(null,"No files provided","json");
            }

            Upload lastUpload = null;
            List<FileResponse> uploadedFiles = new ArrayList<>();

            for (FileUploadDto f : upload.getFiles()) {

                if (f.getBase64File() == null) {
                    continue;
                }

                byte[] data;
                try {
                    data = Base64.getDecoder().decode(f.getBase64File());
                } catch (IllegalArgumentException ex) {
                    return govEsbHelper.failureResponse(null,"Invalid Base64 for file: " + f.getName(),"json");
                }

                String savedFileName =
                        genericSaveFileToDisks(data, DocumentType.ADMISSION_DOCUMENT, upload.getNoticeReference());

                Upload memoUpload = new Upload();
                memoUpload.setFileName(savedFileName);
                memoUpload.setFileType(DocumentType.ADMISSION_DOCUMENT);
                memoUpload.setCreatedBy("SYSTEM");
                memoUpload.setCreatedAt(LocalDateTime.now());

                lastUpload = uploadRepository.save(memoUpload);

                Documents documents = new Documents();
                documents.setMemorandumAppeal(memoAppeal);
                documents.setName(f.getName());
                documents.setPath("documents/" + savedFileName);
                documents.setFile(savedFileName);
                documents.setCreatedBy("SYSTEM");

                admissionDocumentRepository.save(documents);

                FileResponse fr = new FileResponse();
                fr.setFileName(f.getName());
                fr.setFile(savedFileName);
                fr.setFilePath("documents/" + savedFileName);

                uploadedFiles.add(fr);
            }

            memoAppeal.setLabel(Labels.NEW);
            memorandumAppealRepository.save(memoAppeal);

            FiledDocumentsResponse response = new FiledDocumentsResponse();
            response.setReferenceNumber(upload.getNoticeReference());
            response.setFiles(uploadedFiles);
            caseFiledProducer.sendMemorandumAppealDocuments(response);

            // create a response body to send to producer
            ObjectNode data = jsonMapper.createObjectNode();
            data.put("noticeReference", upload.getNoticeReference());
            data.put("message", "Success");
            ObjectNode body = jsonMapper.createObjectNode();
            body.set("data", data);
            String esbResponse = jsonMapper.writeValueAsString(body);
            return govEsbHelper.successResponse(esbResponse, "json");
        } catch (Exception e) {
            return govEsbHelper.failureResponse(null, "Error upload memorandum attachment: " + e.getMessage(), "json");
        }
    }

    @Override
    public String uploadCoaCivilAttBase64(String esbBody) throws Exception {
        try {
            log.info("Request body: {}", esbBody);
            String verifyingBody =
                    govEsbHelper.verifyThenReturnData(esbBody, "json");

            log.info("verification here : {}", verifyingBody);

            if (verifyingBody == null || verifyingBody.isBlank()) {
                return govEsbHelper.failureResponse(
                        null,
                        "Signature verification has failed!!",
                        "json"
                );
            }

            log.info("The verified body is JSON to json {}", verifyingBody);
            JsonMapper jsonMapper = new JsonMapper();
            JsonNode esbDataNode = jsonMapper.readTree(verifyingBody);
            JsonNode esbBodyNode = esbDataNode.get("esbBody");
            // Mapping FileUpload with esbBody to get details
            FileUpload fileUpload =
                    jsonMapper.treeToValue(
                            esbBodyNode,
                            FileUpload.class
                    );

            Optional<AppealNotice> noticeOpt =
                    appealNoticeRepository.findByUuid(UUID.fromString(fileUpload.getCaseCode()));

            if (noticeOpt.isEmpty()) {
                return govEsbHelper.failureResponse(
                        null,
                        "Appeal notice with Code " + fileUpload.getCaseCode() + " not found",
                        "json"
                );
            }

            AppealNotice notice = noticeOpt.get();

            if (notice.getLabel() != Labels.DRAFT) {
                return govEsbHelper.failureResponse(
                        null,
                        "Appeal notice with Code " + fileUpload.getCaseCode() + " documents already filed",
                        "json"
                );
            }

            if (fileUpload.getFiles() == null || fileUpload.getFiles().isEmpty()) {
                return govEsbHelper.failureResponse(
                        null,
                        "No files provided",
                        "json"
                );
            }

            Upload lastUpload = null;
            List<FileResponse> uploadedFiles = new ArrayList<>();
            for (FileUploadDto f : fileUpload.getFiles()) {

                if (f.getBase64File() == null) {
                    continue;
                }

                byte[] data;
                try {
                    data = Base64.getDecoder().decode(f.getBase64File());
                } catch (IllegalArgumentException ex) {
                    return govEsbHelper.failureResponse(
                            null,
                            "Invalid Base64 for file: " + f.getName(),
                            "json"
                    );
                }

                String savedFileName =
                        saveFileToDisksCoa(data, DocumentType.COA_CIVIL_APPLICATION_DOCUMENT, notice);
                log.info("Saved file name: {}", savedFileName);

                Upload upload = new Upload();
                upload.setFileName(savedFileName);
                upload.setFileType(DocumentType.COA_CIVIL_APPLICATION_DOCUMENT);
                upload.setCreatedBy("SYSTEM");
                upload.setCreatedAt(LocalDateTime.now());

                lastUpload = uploadRepository.save(upload);

                Documents documents = new Documents();
                documents.setAppealNotice(notice);
                documents.setName(f.getName());
                documents.setPath("documents/" + savedFileName);
                documents.setFile(savedFileName);
                documents.setCreatedBy("SYSTEM");

                admissionDocumentRepository.save(documents);

                FileResponse fr = new FileResponse();
                fr.setFileName(f.getName());
                fr.setFile(savedFileName);
                fr.setFilePath("documents/" + savedFileName);

                uploadedFiles.add(fr);
            }

            notice.setReferenceNumber(fileUpload.getReferenceNumber());
            notice.setLabel(Labels.NEW);
            appealNoticeRepository.save(notice);

            FiledDocumentsResponse response = new FiledDocumentsResponse();
            response.setReferenceNumber(notice.getReferenceNumber());
            response.setFiles(uploadedFiles);

            caseFiledProducer.sendAdmissionDocuments(response);

            // create a response body to send to producer
            ObjectNode data = jsonMapper.createObjectNode();
            data.put("caseCode", fileUpload.getCaseCode());
            data.put("message", "Success");
            ObjectNode body = jsonMapper.createObjectNode();
            body.set("data", data);
            String esbResponse = jsonMapper.writeValueAsString(body);
            return govEsbHelper.successResponse(esbResponse, "json");
        } catch (Exception e) {
            return govEsbHelper.failureResponse(null, "Error filing coa civil attachment: " + e.getMessage(), "json");
        }
    }


    private Upload getFileByName(String fileName) {
        return uploadRepository.findByFileName(fileName).orElse(null);
    }

    @Override
    public FileMetaData downloadBase64File(String id) {
        Upload upload = getFileById(id);
        if (upload == null) throw new JotException("Could not find specified file for download");
        return doDownLoad(upload, null);
    }

    @Override
    public FileMetaData downloadBase64FileByName(String fileName) {
        Upload upload = getFileByName(fileName);
        if (upload == null) throw new JotException("Could not find specified file for download");
        return doDownLoad(upload, null);
    }

    @Override
    public Upload getFileById(String id) {
        return uploadRepository.findByUuid(parseUuid(id, "file id")).orElse(null);
    }

    private UUID parseUuid(String value, String field) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new JotException("Invalid " + field + ": " + value, ResponseEnum.VALIDATION_ERROR);
        }
    }

    public String getContentType(String filePath) {
        try {
            Path path = Paths.get(filePath);
            String contentType = Files.probeContentType(path);
            if (contentType == null) {
                String extension = getFileExtension(filePath);
                return mimeTypesMap.getOrDefault(extension, "application/octet-stream");
            }
            return contentType;
        } catch (IOException e) {
            throw new RuntimeException("Failed to determine content type", e);
        }
    }

    private String getFileExtension(String filePath) {
        String extension = "";
        int i = filePath.lastIndexOf('.');
        if (i > 0) {
            extension = filePath.substring(i + 1).toLowerCase();
        }
        return extension;
    }

    private static String getMimeType(byte[] data) throws IOException {
        // Use ByteArrayInputStream to create an input stream from byte array
        ByteArrayInputStream stream = new ByteArrayInputStream(data);
        // Guess MIME type from the stream
        String mimeType = URLConnection.guessContentTypeFromStream(stream);
        return mimeType;
    }

    public String convertBytesToBase64(byte[] fileData) {
        // Use the Base64 encoder to encode the byte array
        String base64File = Base64.getEncoder().encodeToString(fileData);
        return base64File;
    }

    @Override
    public Upload uploadMultipartFile(MultipartFile file, String fileDescription, DocumentType documentType) {
        String fileName = saveMultipartFileToDisk(file, documentType);
        Upload fileEntity = new Upload();
        fileEntity.setUuid(UUID.randomUUID());
        fileEntity.setFileDescription(fileDescription == null ? file.getOriginalFilename() : fileDescription);
        fileEntity.setFileName(fileName);
        fileEntity.setFileType(documentType);
        fileEntity.setCreatedBy("createdBy");
        return uploadRepository.save(fileEntity);
    }

    private String saveMultipartFileToDisk(MultipartFile file, DocumentType documentType) {

        String savedFileName = Utils.generateUniqueFileName(Objects.requireNonNull(FilenameUtils.getExtension(file.getOriginalFilename())));
        try {
            return storeFile(file.getBytes(), documentType, savedFileName);
        } catch (IOException e) {
            throw new JotException(e.getMessage());
        }
    }

//    private String getFolder(DocumentType documentType) {
//        log.info("Getting folder for document type: {}", documentType.name());
//        var p = documentTypeFolderConfig.getPaths();
//        if(p == null){
//            throw new JotException("Destination folder for " + documentType.name() + " is not properly configured");
//        }else{
//            String path = p.getOrDefault(documentType.name(),p.get("DEFAULT"));
//            log.info("Resolved folder path: {}", path);
//            log.info("Path folder path: {}", p);
//            return Objects.requireNonNull( path, "Destination folder for " + documentType.name() + " is not properly configured");
//
//        }
//
//
//    }

    private String getFolder(DocumentType documentType) {
        log.info("Getting folder for document type: {}", documentType.name());
        var p = documentTypeFolderConfig.getPaths();
        if (p == null || p.isEmpty()) {
            throw new JotException("Upload paths not configured");
        }
        String path = p.getOrDefault(documentType.name(), p.get("DEFAULT"));
        if (path == null) {
            throw new JotException("Destination folder for " + documentType.name() + " is not configured");
        }

        log.info("Resolved folder path: {}", path);

        // Relative to the storage root; the storage adds file.upload-dir (local) or file.upload.base-dir (SFTP)
        return path;
    }



    private FileMetaData doDownLoad(Upload upload, FileDownload fileDownload) {
        if (upload == null) throw new JotException("Could not find specified file for download");
        // Only downloadFile sends a case code; the by-id and by-name downloads have none to check
        if (fileDownload != null) {
            Optional<Admission> admission =
                    admissionRepository.findByUuid(parseUuid(fileDownload.getCaseCode(), "case code"));
            if (admission.isEmpty()) {
                throw new JotException("Admission with code " + fileDownload.getCaseCode() + " not found",
                        ResponseEnum.NOT_FOUND);
            }
        }

        String filePath = getFolder(upload.getFileType()) + "/" + upload.getFileName();
        log.info("Going to find to {}", filePath);
        var bts = storage.read(filePath);
        var contentType = new Tika().detect(bts, upload.getFileName());
        var downloadable = new FileMetaData(convertBytesToBase64(bts), contentType, upload.getFileName());
        downloadable.setFileDescription(upload.getFileDescription());
        downloadable.setBytes(bts);
        return downloadable;
    }
}
