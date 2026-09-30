package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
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
    private final SftpProperties sftpProperties;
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
                    genericSaveFileToDisks(data, DocumentType.MEMORANDUM_DOCUMENT, upload.getNoticeReference());

            Upload memoUpload = new Upload();
            memoUpload.setFileName(savedFileName);
            memoUpload.setFileType(DocumentType.MEMORANDUM_DOCUMENT);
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


//    private String saveFileToDisks(byte[] data, DocumentType documentType, Admission admission) {
//        Tika tika = new Tika();
//        String extension = fileExtenstionsMap.getOrDefault(tika.detect(data), "pdf");
//
//        String savedFileName = Utils.generateUniqueFileNames(extension, admission);
//
//        String directoryPath = getFolder(documentType) ;
//        log.info("Directory Path: {}", directoryPath);
//        File directory = new File(directoryPath);
//        if (!directory.exists()) {
//            boolean created = directory.mkdirs(); // create all parent directories
//            if (!created) {
//                throw new RuntimeException("Failed to create directory: " + directoryPath);
//            }
//        }
//
//        String filePath = directoryPath + "/" + savedFileName;
//
//        try (FileOutputStream fos = new FileOutputStream(filePath)) {
//            log.info("Saving file to path: {}", filePath);
//            fos.write(data);
//        } catch (FileNotFoundException e) {
//            throw new RuntimeException(e);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//        log.info("File saved successfully: {}", savedFileName);
//        return savedFileName;
//    }


    private String saveFileToDisks(byte[] data, DocumentType documentType, Admission admission) {

        try {
            Tika tika = new Tika();
            String extension = fileExtenstionsMap.getOrDefault(tika.detect(data), "pdf");

            String savedFileName = Utils.generateUniqueFileNames(extension, admission);

            String directoryPath = getFolder(documentType); // e.g /attachments/admission-documents

            log.info("Remote Directory Path: {}", directoryPath);

            ChannelSftp sftp = connect(); // your SFTP connection

            // Create directories if not exist
            createDirectories(sftp, directoryPath);

            String remoteFilePath = directoryPath + "/" + savedFileName;

            // Convert byte[] → InputStream
            try (InputStream inputStream = new ByteArrayInputStream(data)) {

                log.info("Uploading file to: {}", remoteFilePath);

                sftp.put(inputStream, remoteFilePath);
            }

            log.info("File uploaded successfully: {}", savedFileName);

//            return remoteFilePath; // store full path in DB
            return savedFileName; //  store full path in DB


        } catch (Exception e) {
            log.error("SFTP upload failed", e);
            throw new RuntimeException("File upload failed", e);
        }
    }

    private String saveFileToDisksCoa(byte[] data, DocumentType documentType, AppealNotice notice) {

        try {
            Tika tika = new Tika();
            String extension = fileExtenstionsMap.getOrDefault(tika.detect(data), "pdf");

            String savedFileName = Utils.generateUniqueCoaFileNames(extension, notice);

            String directoryPath = getFolder(documentType); // e.g /attachments/admission-documents

            log.info("Remote Directory Path: {}", directoryPath);

            ChannelSftp sftp = connect(); // your SFTP connection

            // Create directories if not exist
            createDirectories(sftp, directoryPath);

            String remoteFilePath = directoryPath + "/" + savedFileName;

            // Convert byte[] → InputStream
            try (InputStream inputStream = new ByteArrayInputStream(data)) {

                log.info("Uploading file to: {}", remoteFilePath);

                sftp.put(inputStream, remoteFilePath);
            }

            log.info("File uploaded successfully: {}", savedFileName);

//            return remoteFilePath; // store full path in DB
            return savedFileName; //  store full path in DB


        } catch (Exception e) {
            log.error("SFTP upload failed", e);
            throw new RuntimeException("File upload failed", e);
        }
    }

    private String genericSaveFileToDisks(byte[] data, DocumentType documentType, String reference) throws Exception {

        try {
            Tika tika = new Tika();

            String mimeType = tika.detect(data);
            String extension = fileExtenstionsMap.getOrDefault(mimeType, "pdf");

            // generate unique file name using reference
            String savedFileName = Utils.genericGenerateUniqueFileNames(extension, reference);

            String directoryPath = getFolder(documentType);
            Path directory = Paths.get(directoryPath);

            log.info("Directory Path: {}", directoryPath);

            if (Files.notExists(directory)) {
                Files.createDirectories(directory);
            }

            Path filePath = directory.resolve(savedFileName);

            log.info("Saving file to path: {}", filePath);

            Files.write(filePath, data);

            log.info("File saved successfully: {}", savedFileName);

            return savedFileName;

        } catch (Exception e) {
            log.error("Error saving file: {}", e.getMessage());
            throw new Exception(e.getMessage());
        }
    }


    @Override
    public FileMetaData downloadFile(FileDownload fileDownload) {
        Upload upload = getFileById(fileDownload.getFileId());
        if (upload == null) throw new JotException("Could find specified file for download");
        return doDownLoad(upload, fileDownload);
    }

    @Override
    public FileMetaData downloadFileByName(String fileName) {
        Upload upload = getFileByName(fileName);
        if (upload == null) throw new JotException("Could find specified file for download");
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
                        genericSaveFileToDisks(data, DocumentType.MEMORANDUM_DOCUMENT, upload.getNoticeReference());

                Upload memoUpload = new Upload();
                memoUpload.setFileName(savedFileName);
                memoUpload.setFileType(DocumentType.MEMORANDUM_DOCUMENT);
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
        return uploadRepository.findById(UUID.fromString(id)).orElse(null);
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
        String folder = getFolder(documentType);
        checkOrCreateFolder(folder);
        String filePath = folder + "/" + savedFileName;
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            fos.write(file.getBytes());
        } catch (IOException e) {
            throw new JotException(e.getMessage());
        }
        return savedFileName;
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

        // combine with base dir (REMOTE server path)
        return documentTypeFolderConfig.getBaseDir() + path;
    }


    private ChannelSftp connect() throws Exception {

        JSch jsch = new JSch();
        Session session = jsch.getSession(
                sftpProperties.getUsername(),
                sftpProperties.getHost(),
                sftpProperties.getPort()
        );

        session.setPassword(sftpProperties.getPassword());
        session.setConfig("StrictHostKeyChecking", "no");

        session.connect();

        Channel channel = session.openChannel("sftp");
        channel.connect();

        return (ChannelSftp) channel;
    }

    private void createDirectories(ChannelSftp sftp, String path) throws Exception {

        String[] folders = path.split("/");
        String current = "";

        for (String folder : folders) {
            if (folder.isEmpty()) continue;

            current += "/" + folder;

            try {
                sftp.cd(current);
            } catch (Exception e) {
                sftp.mkdir(current);
            }
        }
    }

    private void checkOrCreateFolder(String folderPath) {
        File folder = new File(folderPath);
        if ((!folder.exists())) throw new JotException("Upload folder not configured");
    }

    private FileMetaData doDownLoad(Upload upload, FileDownload fileDownload) {
        if (upload == null) throw new JotException("Could not find specified file for download");
        try {
            Optional<Admission> employee = admissionRepository.findById(UUID.fromString(fileDownload.getCaseCode()));
            if (employee.isEmpty()) {
                throw new JotException("Admission with code " + fileDownload.getCaseCode() + " not found");
            }

            String filePath = getFolder(upload.getFileType()) + "/" + upload.getFileName();
            log.info("Going to find to {}", filePath);
            var contentType = getContentType(filePath);
            var bts = Files.readAllBytes(Paths.get(filePath));
            var downloadable = new FileMetaData(convertBytesToBase64(bts), contentType, upload.getFileName());
            downloadable.setFileDescription(upload.getFileDescription());
            downloadable.setBytes(bts);
            return downloadable;
        } catch (NoSuchFileException e) {
            throw new JotException("No Such File");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
