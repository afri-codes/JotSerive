package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.DocumentFileDto;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.DocumentUploadRequest;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities.UploadDocument;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.repositories.UploadDocumentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services.DocumentStorage;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services.DocumentUploadService;
import tz.com.jotStakeholder.jotStakeHolderService.config.DocumentTypeFolderConfig;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentUploadServiceTest {

    private static final String DOCX_MIME = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    private static final String TODAY = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

    @Mock
    private UploadDocumentRepository repository;

    @Mock
    private DocumentStorage storage;

    private DocumentUploadService service;

    @BeforeEach
    void setUp() {
        DocumentTypeFolderConfig folders = new DocumentTypeFolderConfig();
        folders.setBaseDir("/attachments");
        folders.setPaths(Map.of("DEFAULT", "/others"));

        service = new DocumentUploadService(repository, folders, storage);
        ReflectionTestUtils.setField(service, "maxFiles", 10);
    }

    private void saveReturnsInput() {
        when(repository.saveAllAndFlush(anyList())).thenAnswer(inv -> inv.getArgument(0));
    }

    private static DocumentUploadRequest request(DocumentFileDto... files) {
        return new DocumentUploadRequest(new ArrayList<>(List.of(files)));
    }

    private static DocumentFileDto file(byte[] content, String name) {
        return new DocumentFileDto(SampleFiles.base64(content), name, "desc of " + name);
    }

    // ---------- upload: accepted types ----------

    static Stream<Arguments> allowedFiles() {
        return Stream.of(
                Arguments.of("pdf", SampleFiles.pdf(), "application/pdf", "pdf", "DOC"),
                Arguments.of("doc", SampleFiles.doc(), "application/msword", "doc", "DOC"),
                Arguments.of("docx", SampleFiles.docx(), DOCX_MIME, "docx", "DOC"),
                Arguments.of("jpg", SampleFiles.jpg(), "image/jpeg", "jpg", "IMG"),
                Arguments.of("png", SampleFiles.png(), "image/png", "png", "IMG")
        );
    }

    @ParameterizedTest(name = "{0} is accepted")
    @MethodSource("allowedFiles")
    void uploadAcceptsAllowedTypes(String label, byte[] content, String mime, String extension, String prefix) {
        saveReturnsInput();

        List<UploadDocument> saved = service.upload(request(file(content, "my-file")));

        assertThat(saved).hasSize(1);
        UploadDocument doc = saved.get(0);
        assertThat(doc.getMimeType()).isEqualTo(mime);
        assertThat(doc.getExtension()).isEqualTo(extension);
        assertThat(doc.getReferenceNumber()).matches(prefix + "-" + TODAY + "-[A-Z0-9]{8}");
        assertThat(doc.getFileName()).isEqualTo(doc.getReferenceNumber() + "." + extension);
        assertThat(doc.getFilePath()).isEqualTo("/others/" + doc.getFileName());
        assertThat(doc.getOriginalName()).isEqualTo("my-file");
        assertThat(doc.getDescription()).isEqualTo("desc of my-file");
        assertThat(doc.getFileSize()).isEqualTo(content.length);
    }

    @Test
    void uploadStoresTheDecodedBytesOnSftp() {
        saveReturnsInput();
        byte[] pdf = SampleFiles.pdf();

        UploadDocument doc = service.upload(request(file(pdf, "a.pdf"))).get(0);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<LinkedHashMap<String, byte[]>> stored = ArgumentCaptor.forClass(LinkedHashMap.class);
        verify(storage).storeAll(eq("/others"), stored.capture());
        assertThat(stored.getValue()).containsOnlyKeys(doc.getFilePath());
        assertThat(stored.getValue().get(doc.getFilePath())).isEqualTo(pdf);
    }

    @Test
    void uploadAcceptsDataUriPrefix() {
        saveReturnsInput();
        DocumentFileDto dataUri = new DocumentFileDto(
                "data:application/pdf;base64," + SampleFiles.base64(SampleFiles.pdf()), "a.pdf", null);

        UploadDocument doc = service.upload(request(dataUri)).get(0);

        assertThat(doc.getMimeType()).isEqualTo("application/pdf");
    }

    @Test
    void uploadDetectsTypeFromContentNotName() {
        saveReturnsInput();

        // a PNG named .pdf is still stored as a PNG
        UploadDocument doc = service.upload(request(file(SampleFiles.png(), "scan.pdf"))).get(0);

        assertThat(doc.getMimeType()).isEqualTo("image/png");
        assertThat(doc.getReferenceNumber()).startsWith("IMG-");
    }

    @Test
    void uploadSeveralFilesGivesEachItsOwnReference() {
        saveReturnsInput();

        List<UploadDocument> saved = service.upload(request(
                file(SampleFiles.pdf(), "a.pdf"),
                file(SampleFiles.docx(), "b.docx"),
                file(SampleFiles.png(), "c.png")));

        assertThat(saved).extracting(UploadDocument::getOriginalName).containsExactly("a.pdf", "b.docx", "c.png");
        assertThat(saved).extracting(UploadDocument::getReferenceNumber).doesNotHaveDuplicates();
        verify(storage, times(1)).storeAll(anyString(), any());
    }

    // ---------- upload: rejected input ----------

    static Stream<Arguments> rejectedFiles() {
        return Stream.of(
                Arguments.of("txt", SampleFiles.txt(), "text/plain"),
                Arguments.of("xlsx", SampleFiles.xlsx(), "application/x-tika-ooxml"),
                Arguments.of("xls", SampleFiles.xls(), "application/x-tika-msoffice")
        );
    }

    @ParameterizedTest(name = "{0} is rejected")
    @MethodSource("rejectedFiles")
    void uploadRejectsOtherTypes(String label, byte[] content, String detected) {
        assertThatThrownBy(() -> service.upload(request(file(content, "x." + label))))
                .isInstanceOf(JotException.class)
                .hasMessage("File 1 (x." + label + "): The file must be a pdf, doc, docx, jpg or png (detected: "
                        + detected + ").")
                .extracting(e -> ((JotException) e).getRespEnum()).isEqualTo(ResponseEnum.VALIDATION_ERROR);

        verify(storage, never()).storeAll(anyString(), any());
        verify(repository, never()).saveAllAndFlush(anyList());
    }

    @Test
    void uploadRejectsWholeRequestWhenOneFileIsBad() {
        assertThatThrownBy(() -> service.upload(request(
                file(SampleFiles.pdf(), "good.pdf"),
                file(SampleFiles.txt(), "bad.txt"))))
                .isInstanceOf(JotException.class)
                .hasMessageStartingWith("File 2 (bad.txt):");

        verify(storage, never()).storeAll(anyString(), any());
        verify(repository, never()).saveAllAndFlush(anyList());
    }

    @Test
    void uploadRejectsInvalidBase64() {
        DocumentFileDto broken = new DocumentFileDto("not base64 !!!", "broken.pdf", null);

        assertThatThrownBy(() -> service.upload(request(broken)))
                .isInstanceOf(JotException.class)
                .hasMessage("File 1 (broken.pdf): The file is not valid base64.");
    }

    @Test
    void uploadRejectsEmptyFile() {
        DocumentFileDto empty = new DocumentFileDto("data:application/pdf;base64,", "empty.pdf", null);

        assertThatThrownBy(() -> service.upload(request(empty)))
                .isInstanceOf(JotException.class)
                .hasMessage("File 1 (empty.pdf): The file is empty.");
    }

    @Test
    void uploadAllowsExactlyTheMaximumNumberOfFiles() {
        saveReturnsInput();
        DocumentFileDto[] ten = IntStream.range(0, 10)
                .mapToObj(i -> file(SampleFiles.pdf(), i + ".pdf")).toArray(DocumentFileDto[]::new);

        assertThat(service.upload(request(ten))).hasSize(10);
    }

    @Test
    void uploadRejectsMoreThanTheMaximumNumberOfFiles() {
        DocumentFileDto[] eleven = IntStream.range(0, 11)
                .mapToObj(i -> file(SampleFiles.pdf(), i + ".pdf")).toArray(DocumentFileDto[]::new);

        assertThatThrownBy(() -> service.upload(request(eleven)))
                .isInstanceOf(JotException.class)
                .hasMessage("You can upload at most 10 files per request (received 11).")
                .extracting(e -> ((JotException) e).getRespEnum()).isEqualTo(ResponseEnum.VALIDATION_ERROR);

        verify(storage, never()).storeAll(anyString(), any());
    }

    @Test
    void uploadMaximumComesFromConfiguration() {
        ReflectionTestUtils.setField(service, "maxFiles", 2);

        assertThatThrownBy(() -> service.upload(request(
                file(SampleFiles.pdf(), "1.pdf"), file(SampleFiles.pdf(), "2.pdf"), file(SampleFiles.pdf(), "3.pdf"))))
                .hasMessage("You can upload at most 2 files per request (received 3).");
    }

    // ---------- upload: reference numbers and failures ----------

    @Test
    void uploadRetriesWhenReferenceNumberIsTaken() {
        saveReturnsInput();
        when(repository.existsByReferenceNumber(anyString())).thenReturn(true, true, false);

        UploadDocument doc = service.upload(request(file(SampleFiles.pdf(), "a.pdf"))).get(0);

        verify(repository, times(3)).existsByReferenceNumber(anyString());
        assertThat(doc.getReferenceNumber()).matches("DOC-" + TODAY + "-[A-Z0-9]{8}");
    }

    @Test
    void uploadRemovesStoredFilesWhenSavingRecordsFails() {
        when(repository.saveAllAndFlush(anyList())).thenThrow(new IllegalStateException("db down"));

        assertThatThrownBy(() -> service.upload(request(
                file(SampleFiles.pdf(), "a.pdf"), file(SampleFiles.png(), "b.png"))))
                .isInstanceOf(IllegalStateException.class);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<LinkedHashMap<String, byte[]>> stored = ArgumentCaptor.forClass(LinkedHashMap.class);
        verify(storage).storeAll(anyString(), stored.capture());
        verify(storage).removeAll(stored.getValue().keySet());
    }

    @Test
    void uploadDoesNotSaveRecordsWhenStorageFails() {
        doThrow(new JotException("File storage operation failed")).when(storage).storeAll(anyString(), any());

        assertThatThrownBy(() -> service.upload(request(file(SampleFiles.pdf(), "a.pdf"))))
                .hasMessage("File storage operation failed");

        verify(repository, never()).saveAllAndFlush(anyList());
    }

    // ---------- download ----------

    private static UploadDocument storedDocument() {
        UploadDocument doc = new UploadDocument();
        doc.setReferenceNumber("DOC-20261130-ABCD1234");
        doc.setFileName("DOC-20261130-ABCD1234.pdf");
        doc.setFilePath("/attachments/others/DOC-20261130-ABCD1234.pdf");
        doc.setMimeType("application/pdf");
        doc.setExtension("pdf");
        return doc;
    }

    @Test
    void downloadReturnsRecordAndContent() {
        UploadDocument doc = storedDocument();
        when(repository.findByReferenceNumber("DOC-20261130-ABCD1234")).thenReturn(Optional.of(doc));
        when(storage.read(doc.getFilePath())).thenReturn(SampleFiles.pdf());

        DocumentUploadService.DownloadedDocument downloaded = service.download("DOC-20261130-ABCD1234");

        assertThat(downloaded.document()).isSameAs(doc);
        assertThat(downloaded.content()).isEqualTo(SampleFiles.pdf());
    }

    @Test
    void downloadUnknownReferenceIsNotFound() {
        when(repository.findByReferenceNumber("DOC-X")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.download("DOC-X"))
                .isInstanceOf(JotException.class)
                .hasMessage("Document with reference DOC-X not found")
                .extracting(e -> ((JotException) e).getRespEnum()).isEqualTo(ResponseEnum.NOT_FOUND);
        verify(storage, never()).read(anyString());
    }

    @Test
    void downloadDeletedDocumentIsNotFound() {
        UploadDocument doc = storedDocument();
        doc.setDeletedAt(LocalDateTime.now());
        when(repository.findByReferenceNumber(doc.getReferenceNumber())).thenReturn(Optional.of(doc));

        assertThatThrownBy(() -> service.download(doc.getReferenceNumber()))
                .hasMessage("Document with reference " + doc.getReferenceNumber() + " not found");
        verify(storage, never()).read(anyString());
    }
}
