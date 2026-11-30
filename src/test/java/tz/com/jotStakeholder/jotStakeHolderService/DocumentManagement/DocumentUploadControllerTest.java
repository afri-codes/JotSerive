package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.controllers.DocumentUploadController;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.DocumentFileDto;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.DocumentUploadRequest;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities.UploadDocument;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services.DocumentUploadService;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotExceptionHandler;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** HTTP-level tests for DocumentUploadController; the service is mocked, so no database or SFTP is used. */
@ExtendWith(MockitoExtension.class)
class DocumentUploadControllerTest {

    private static final String BASE = "/api/document-upload";
    private static final String REF = "DOC-20261130-ABCD1234";

    @Mock
    private DocumentUploadService service;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        ApiResponseUtil apiResponseUtil = new ApiResponseUtil();
        mockMvc = MockMvcBuilders
                .standaloneSetup(new DocumentUploadController(service, apiResponseUtil))
                .setControllerAdvice(new JotExceptionHandler(apiResponseUtil))
                // jackson-dataformat-xml is on the classpath; plain Spring MVC would answer in XML,
                // while Spring Boot prefers JSON. Ask for JSON like API clients do.
                .defaultRequest(get("/").accept(MediaType.APPLICATION_JSON))
                .build();
    }

    private static UploadDocument document(String reference, String originalName, String extension, String mime) {
        UploadDocument doc = new UploadDocument();
        doc.setReferenceNumber(reference);
        doc.setOriginalName(originalName);
        doc.setFileName(reference + "." + extension);
        doc.setFilePath("/attachments/others/" + reference + "." + extension);
        doc.setExtension(extension);
        doc.setMimeType(mime);
        doc.setDescription("Supporting affidavit");
        return doc;
    }

    private String uploadBody(Object... files) throws Exception {
        return objectMapper.writeValueAsString(Map.of("files", List.of(files)));
    }

    // ---------- POST /base64 ----------

    @Test
    void uploadReturnsReferenceNumberAndFileNameForEachFile() throws Exception {
        when(service.upload(any())).thenReturn(List.of(
                document(REF, "affidavit.pdf", "pdf", "application/pdf"),
                document("IMG-20261130-ZZZZ9999", null, "png", "image/png")));

        mockMvc.perform(post(BASE + "/base64")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(uploadBody(
                                Map.of("base64File", SampleFiles.base64(SampleFiles.pdf()), "name", "affidavit.pdf"),
                                Map.of("base64File", SampleFiles.base64(SampleFiles.png())))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].referenceNumber").value(REF))
                .andExpect(jsonPath("$.data[0].fileName").value("affidavit.pdf"))
                // no name given -> stored name
                .andExpect(jsonPath("$.data[1].referenceNumber").value("IMG-20261130-ZZZZ9999"))
                .andExpect(jsonPath("$.data[1].fileName").value("IMG-20261130-ZZZZ9999.png"))
                // only the two agreed fields are returned
                .andExpect(jsonPath("$.data[0].filePath").doesNotExist())
                .andExpect(jsonPath("$.data[0].mimeType").doesNotExist());
    }

    @Test
    void uploadPassesAllFilesToTheService() throws Exception {
        when(service.upload(any())).thenReturn(List.of());

        mockMvc.perform(post(BASE + "/base64")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(uploadBody(
                                Map.of("base64File", "AAA=", "name", "a.pdf", "description", "first"),
                                Map.of("base64File", "BBB=", "name", "b.pdf"))))
                .andExpect(status().isOk());

        ArgumentCaptor<DocumentUploadRequest> captor = ArgumentCaptor.forClass(DocumentUploadRequest.class);
        verify(service).upload(captor.capture());
        assertThat(captor.getValue().getFiles())
                .extracting(DocumentFileDto::getName, DocumentFileDto::getDescription)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("a.pdf", "first"),
                        org.assertj.core.groups.Tuple.tuple("b.pdf", null));
    }

    @Test
    void uploadFileNameUsesExtensionOfRealType() throws Exception {
        // uploader called it ".pdf" but it was detected as a PNG
        when(service.upload(any())).thenReturn(List.of(document("IMG-20261130-ZZZZ9999", "scan.pdf", "png", "image/png")));

        mockMvc.perform(post(BASE + "/base64")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(uploadBody(Map.of("base64File", "AAA=", "name", "scan.pdf"))))
                .andExpect(jsonPath("$.data[0].fileName").value("scan.png"));
    }

    @Test
    void uploadWithoutFilesIsValidationError() throws Exception {
        mockMvc.perform(post(BASE + "/base64")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"files\": []}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.message").value(containsString("At least one file must be provided")));

        verify(service, never()).upload(any());
    }

    @Test
    void uploadWithMissingFilesFieldIsValidationError() throws Exception {
        mockMvc.perform(post(BASE + "/base64")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("At least one file must be provided")));
    }

    @Test
    void uploadWithBlankBase64IsValidationError() throws Exception {
        mockMvc.perform(post(BASE + "/base64")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(uploadBody(Map.of("base64File", " ", "name", "a.pdf"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("base64File Must be provided")));

        verify(service, never()).upload(any());
    }

    @Test
    void uploadServiceRejectionIsReturnedAsBadRequest() throws Exception {
        when(service.upload(any())).thenThrow(new JotException(
                "File 1 (notes.txt): The file must be a pdf, doc, docx, jpg or png (detected: text/plain).",
                ResponseEnum.VALIDATION_ERROR));

        mockMvc.perform(post(BASE + "/base64")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(uploadBody(Map.of("base64File", "aGVsbG8=", "name", "notes.txt"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.message").value(
                        "File 1 (notes.txt): The file must be a pdf, doc, docx, jpg or png (detected: text/plain)."));
    }

    // ---------- GET /{referenceNumber} ----------

    @Test
    void downloadReturnsRawFileAsAttachment() throws Exception {
        byte[] pdf = SampleFiles.pdf();
        when(service.download(REF)).thenReturn(new DocumentUploadService.DownloadedDocument(
                document(REF, "affidavit.pdf", "pdf", "application/pdf"), pdf));

        mockMvc.perform(get(BASE + "/" + REF))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andExpect(header().longValue(HttpHeaders.CONTENT_LENGTH, pdf.length))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("attachment")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("affidavit.pdf")))
                .andExpect(content().bytes(pdf));
    }

    @Test
    void downloadInlineOpensInBrowser() throws Exception {
        when(service.download(REF)).thenReturn(new DocumentUploadService.DownloadedDocument(
                document(REF, "affidavit.pdf", "pdf", "application/pdf"), SampleFiles.pdf()));

        mockMvc.perform(get(BASE + "/" + REF).param("inline", "true"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("inline")));
    }

    @Test
    void downloadWithoutOriginalNameUsesStoredName() throws Exception {
        when(service.download(REF)).thenReturn(new DocumentUploadService.DownloadedDocument(
                document(REF, null, "pdf", "application/pdf"), SampleFiles.pdf()));

        mockMvc.perform(get(BASE + "/" + REF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString(REF + ".pdf")));
    }

    @Test
    void downloadUnknownReferenceIsNotFound() throws Exception {
        when(service.download("DOC-X")).thenThrow(
                new JotException("Document with reference DOC-X not found", ResponseEnum.NOT_FOUND));

        mockMvc.perform(get(BASE + "/DOC-X"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.message").value("Document with reference DOC-X not found"));
    }

    // ---------- GET /{referenceNumber}/base64 ----------

    @Test
    void downloadBase64ReturnsMetadataAndContent() throws Exception {
        byte[] pdf = SampleFiles.pdf();
        when(service.download(REF)).thenReturn(new DocumentUploadService.DownloadedDocument(
                document(REF, "affidavit.pdf", "pdf", "application/pdf"), pdf));

        mockMvc.perform(get(BASE + "/" + REF + "/base64"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.referenceNumber").value(REF))
                .andExpect(jsonPath("$.data.fileName").value("affidavit.pdf"))
                .andExpect(jsonPath("$.data.base64File").value(SampleFiles.base64(pdf)))
                // DocumentBase64Response carries only referenceNumber, fileName and base64File
                .andExpect(jsonPath("$.data.contentType").doesNotExist())
                .andExpect(jsonPath("$.data.fileSize").doesNotExist());
    }

    @Test
    void downloadBase64UnknownReferenceIsNotFound() throws Exception {
        when(service.download("DOC-X")).thenThrow(
                new JotException("Document with reference DOC-X not found", ResponseEnum.NOT_FOUND));

        mockMvc.perform(get(BASE + "/DOC-X/base64"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Document with reference DOC-X not found"));
    }

    @Test
    void downloadMissingFileOnStorageIsNotFound() throws Exception {
        when(service.download(REF)).thenThrow(new JotException(
                "File /attachments/others/" + REF + ".pdf not found on storage", ResponseEnum.NOT_FOUND));

        mockMvc.perform(get(BASE + "/" + REF + "/base64"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("not found on storage")));
    }
}
