package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileDownload;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileMetaData;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileUpload;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileUploadDto;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities.Upload;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.repositories.UploadRepository;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services.DocumentLocalStorage;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services.FileServiceImpl;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionDocumentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AppealNoticeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.MemorandumAppealRepository;
import tz.com.jotStakeholder.jotStakeHolderService.config.DocumentTypeFolderConfig;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.EsbRequestService;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.DocumentType;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.CaseFiledProducer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Checks that FileServiceImpl saves through the configured DocumentStorage: with local storage the
 * admission upload lands under file.upload-dir + file.upload.paths.ADMISSION_DOCUMENT.
 */
@ExtendWith(MockitoExtension.class)
class FileServiceImplStorageTest {

    @TempDir
    Path uploadDir;

    @Mock private UploadRepository uploadRepository;
    @Mock private AdmissionRepository admissionRepository;
    @Mock private AdmissionDocumentRepository admissionDocumentRepository;
    @Mock private CaseFiledProducer caseFiledProducer;
    @Mock private MemorandumAppealRepository memorandumAppealRepository;
    @Mock private GovEsbHelper5 govEsbHelper;
    @Mock private EsbRequestService esbRequestService;
    @Mock private AppealNoticeRepository appealNoticeRepository;

    private FileServiceImpl fileService;

    @BeforeEach
    void setUp() {
        DocumentTypeFolderConfig folders = new DocumentTypeFolderConfig();
        folders.setPaths(Map.of("ADMISSION_DOCUMENT", "/documents", "DEFAULT", "/others"));

        fileService = new FileServiceImpl(uploadRepository, folders, admissionRepository,
                admissionDocumentRepository, caseFiledProducer, memorandumAppealRepository,
                new DocumentLocalStorage(uploadDir.toString()), govEsbHelper, esbRequestService,
                appealNoticeRepository);
    }

    @Test
    void admissionUploadIsSavedUnderUploadDirWithLocalStorage() throws IOException {
        UUID caseCode = UUID.randomUUID();
        Admission admission = new Admission();
        admission.setLabel(Labels.DRAFT);
        admission.setReferenceNumber("REF-001");
        when(admissionRepository.findByUuid(caseCode)).thenReturn(Optional.of(admission));
        when(uploadRepository.save(any(Upload.class))).thenAnswer(inv -> inv.getArgument(0));

        Upload saved = fileService.uploadFileBase64(new FileUpload(caseCode.toString(), "REF-001",
                List.of(new FileUploadDto(SampleFiles.base64(SampleFiles.pdf()), "plaint.pdf"))));

        Path stored = uploadDir.resolve("documents").resolve(saved.getFileName());
        assertThat(stored).exists();
        assertThat(Files.readAllBytes(stored)).isEqualTo(SampleFiles.pdf());
        try (Stream<Path> files = Files.list(uploadDir.resolve("documents"))) {
            assertThat(files).hasSize(1);
        }
        assertThat(admission.getLabel()).isEqualTo(Labels.NEW);
    }

    // ---------- downloads ----------

    /** Puts a file on the (temporary) local storage and returns its Upload record. */
    private Upload storedUpload(String fileName) throws IOException {
        Files.createDirectories(uploadDir.resolve("documents"));
        Files.write(uploadDir.resolve("documents").resolve(fileName), SampleFiles.pdf());
        Upload upload = new Upload();
        upload.setFileName(fileName);
        upload.setFileType(DocumentType.ADMISSION_DOCUMENT);
        upload.setFileDescription("Plaint");
        return upload;
    }

    @Test
    void downloadBase64FileByUuidNoLongerFailsWithoutCaseCode() throws IOException {
        Upload upload = storedUpload("plaint.pdf");
        when(uploadRepository.findByUuid(upload.getUuid())).thenReturn(Optional.of(upload));

        FileMetaData result = fileService.downloadBase64File(upload.getUuid().toString());

        assertThat(result.getBase64()).isEqualTo(SampleFiles.base64(SampleFiles.pdf()));
        assertThat(result.getContentType()).isEqualTo("application/pdf");
        assertThat(result.getFileName()).isEqualTo("plaint.pdf");
        assertThat(result.getFileDescription()).isEqualTo("Plaint");
    }

    @Test
    void downloadBase64FileByNameNoLongerFailsWithoutCaseCode() throws IOException {
        Upload upload = storedUpload("plaint.pdf");
        when(uploadRepository.findByFileName("plaint.pdf")).thenReturn(Optional.of(upload));

        assertThat(fileService.downloadBase64FileByName("plaint.pdf").getBytes()).isEqualTo(SampleFiles.pdf());
    }

    @Test
    void downloadFileByNameNoLongerFailsWithoutCaseCode() throws IOException {
        Upload upload = storedUpload("plaint.pdf");
        when(uploadRepository.findByFileName("plaint.pdf")).thenReturn(Optional.of(upload));

        assertThat(fileService.downloadFileByName("plaint.pdf").getBytes()).isEqualTo(SampleFiles.pdf());
    }

    @Test
    void downloadFileChecksTheAdmissionByUuid() throws IOException {
        Upload upload = storedUpload("plaint.pdf");
        UUID caseCode = UUID.randomUUID();
        when(uploadRepository.findByUuid(upload.getUuid())).thenReturn(Optional.of(upload));
        when(admissionRepository.findByUuid(caseCode)).thenReturn(Optional.of(new Admission()));

        FileMetaData result = fileService.downloadFile(new FileDownload(caseCode.toString(), upload.getUuid().toString()));

        assertThat(result.getBytes()).isEqualTo(SampleFiles.pdf());
    }

    @Test
    void downloadFileWithUnknownAdmissionIsNotFound() throws IOException {
        Upload upload = storedUpload("plaint.pdf");
        UUID caseCode = UUID.randomUUID();
        when(uploadRepository.findByUuid(upload.getUuid())).thenReturn(Optional.of(upload));
        when(admissionRepository.findByUuid(caseCode)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fileService.downloadFile(new FileDownload(caseCode.toString(), upload.getUuid().toString())))
                .isInstanceOf(JotException.class)
                .hasMessage("Admission with code " + caseCode + " not found")
                .extracting(e -> ((JotException) e).getRespEnum()).isEqualTo(ResponseEnum.NOT_FOUND);
    }

    @Test
    void downloadWithInvalidIdIsValidationError() {
        assertThatThrownBy(() -> fileService.downloadBase64File("42"))
                .isInstanceOf(JotException.class)
                .hasMessage("Invalid file id: 42")
                .extracting(e -> ((JotException) e).getRespEnum()).isEqualTo(ResponseEnum.VALIDATION_ERROR);
    }

    @Test
    void downloadUnknownFileIsReported() {
        UUID id = UUID.randomUUID();
        when(uploadRepository.findByUuid(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fileService.downloadBase64File(id.toString()))
                .hasMessage("Could not find specified file for download");
    }
}
