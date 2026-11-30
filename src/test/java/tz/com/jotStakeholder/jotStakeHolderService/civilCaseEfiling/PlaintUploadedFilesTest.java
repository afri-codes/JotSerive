package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities.UploadDocument;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.repositories.UploadDocumentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Documents;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileResponse;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionDocumentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.RemarkRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CivilPlaintFiledEvent;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.service.CodeValidationCheck;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CaseAdmissionDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CivilPlaintDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.DocumentFileReference;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service.CivilAdmissionService;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service.CivilCasePartiesService;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service.CivilEFilingServiceImpl;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service.CivilLagalPractitionerService;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** The files of a civil plaint are reference numbers from POST /api/document-upload/base64. */
@ExtendWith(MockitoExtension.class)
class PlaintUploadedFilesTest {

    @Mock private CivilAdmissionService civilAdmissionService;
    @Mock private RemarkRepository remarkRepository;
    @Mock private CivilCasePartiesService civilCasePartiesService;
    @Mock private CivilLagalPractitionerService civilLagalPractitionerService;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private CodeValidationCheck codeValidationCheck;
    @Mock private UploadDocumentRepository uploadDocumentRepository;
    @Mock private AdmissionDocumentRepository admissionDocumentRepository;
    @Mock private AdmissionRepository admissionRepository;

    @InjectMocks
    private CivilEFilingServiceImpl service;

    @BeforeEach
    void validApiKey() {
        when(codeValidationCheck.isCodeValid(any())).thenReturn(true);
    }

    private static CivilPlaintDto plaint(DocumentFileReference... files) {
        CivilPlaintDto dto = new CivilPlaintDto();
        dto.setAdmission(new CaseAdmissionDto());
        dto.setFiles(List.of(files));
        return dto;
    }

    private static UploadDocument upload(String reference, String originalName) {
        UploadDocument upload = new UploadDocument();
        upload.setReferenceNumber(reference);
        upload.setOriginalName(originalName);
        upload.setFileName(reference + ".pdf");
        upload.setFilePath("/others/" + reference + ".pdf");
        return upload;
    }

    private void uploaded(UploadDocument... uploads) {
        for (UploadDocument u : uploads) {
            when(uploadDocumentRepository.findByReferenceNumber(u.getReferenceNumber())).thenReturn(Optional.of(u));
        }
    }

    @Test
    void uploadedFilesAreAttachedToTheNewAdmission() {
        uploaded(upload("DOC-1", "plaint.pdf"), upload("DOC-2", "affidavit.pdf"));
        Admission admission = new Admission();
        admission.setReferenceNumber("ADM-1");
        when(civilAdmissionService.admissionPlaintServiceMethod(any())).thenReturn(admission);

        CivilPlaintDto dto = plaint(new DocumentFileReference("DOC-1", "Plaint"), new DocumentFileReference("DOC-2", null));
        assertThat(service.plaintCase(dto)).isSameAs(admission);

        ArgumentCaptor<Documents> saved = ArgumentCaptor.forClass(Documents.class);
        verify(admissionDocumentRepository, times(2)).save(saved.capture());
        Documents first = saved.getAllValues().get(0);
        assertThat(first.getAdmission()).isSameAs(admission);
        assertThat(first.getName()).isEqualTo("Plaint");                    // name given in the plaint
        assertThat(first.getFile()).isEqualTo("DOC-1.pdf");
        assertThat(first.getPath()).isEqualTo("/others/DOC-1.pdf");
        assertThat(saved.getAllValues().get(1).getName()).isEqualTo("affidavit.pdf"); // name from upload

        // the Kafka event still carries the file references
        ArgumentCaptor<CivilPlaintFiledEvent> event = ArgumentCaptor.forClass(CivilPlaintFiledEvent.class);
        verify(eventPublisher).publishEvent(event.capture());
        assertThat(event.getValue().civilPlaintDto().getFiles())
                .extracting(DocumentFileReference::getReferenceNumber).containsExactly("DOC-1", "DOC-2");

        // ...and the documents message that used to come from the separate upload step
        assertThat(event.getValue().filedDocuments().getReferenceNumber()).isEqualTo("ADM-1");
        assertThat(event.getValue().filedDocuments().getFiles())
                .extracting(FileResponse::getFileName, FileResponse::getReferenceNumber,
                        FileResponse::getFilePath, FileResponse::getFile)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("Plaint", "DOC-1", "/others/DOC-1.pdf", "DOC-1.pdf"),
                        org.assertj.core.groups.Tuple.tuple("affidavit.pdf", "DOC-2", "/others/DOC-2.pdf", "DOC-2.pdf"));
    }

    @Test
    void admissionMovesFromDraftToNewBecauseDocumentsCameWithThePlaint() {
        uploaded(upload("DOC-1", null));
        Admission admission = new Admission();
        admission.setLabel(Labels.DRAFT);
        when(civilAdmissionService.admissionPlaintServiceMethod(any())).thenReturn(admission);

        service.plaintCase(plaint(new DocumentFileReference("DOC-1", null)));

        assertThat(admission.getLabel()).isEqualTo(Labels.NEW);
        verify(admissionRepository).save(admission);
    }

    @Test
    void unknownReferenceIsRejectedBeforeAnythingIsSaved() {
        when(uploadDocumentRepository.findByReferenceNumber("DOC-X")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.plaintCase(plaint(new DocumentFileReference("DOC-X", null))))
                .isInstanceOf(JotException.class)
                .hasMessage("Uploaded file DOC-X not found")
                .extracting(e -> ((JotException) e).getRespEnum()).isEqualTo(ResponseEnum.VALIDATION_ERROR);

        verify(civilAdmissionService, never()).admissionPlaintServiceMethod(any());
        verify(admissionDocumentRepository, never()).save(any());
    }

    @Test
    void deletedUploadIsRejected() {
        UploadDocument deleted = upload("DOC-1", null);
        deleted.setDeletedAt(LocalDateTime.now());
        uploaded(deleted);

        assertThatThrownBy(() -> service.plaintCase(plaint(new DocumentFileReference("DOC-1", null))))
                .hasMessage("Uploaded file DOC-1 not found");
        verify(civilAdmissionService, never()).admissionPlaintServiceMethod(any());
    }

    @Test
    void sameReferenceTwiceIsRejected() {
        uploaded(upload("DOC-1", null));

        assertThatThrownBy(() -> service.plaintCase(plaint(
                new DocumentFileReference("DOC-1", null), new DocumentFileReference("DOC-1", null))))
                .hasMessage("File DOC-1 is listed more than once");
        verify(civilAdmissionService, never()).admissionPlaintServiceMethod(any());
    }

    @Test
    void fileAlreadyAttachedToAnotherCaseIsRejected() {
        uploaded(upload("DOC-1", null));
        when(admissionDocumentRepository.existsByFile("DOC-1.pdf")).thenReturn(true);

        assertThatThrownBy(() -> service.plaintCase(plaint(new DocumentFileReference("DOC-1", null))))
                .hasMessage("File DOC-1 is already attached to another case");
        verify(civilAdmissionService, never()).admissionPlaintServiceMethod(any());
        verify(admissionDocumentRepository, never()).save(any());
    }

    @Test
    void invalidApiKeyIsStillCheckedFirst() {
        when(codeValidationCheck.isCodeValid(any())).thenReturn(false);

        assertThatThrownBy(() -> service.plaintCase(plaint(new DocumentFileReference("DOC-1", null))))
                .hasMessage("The institution Api Key given is inactive or there is no Api Key");
        verify(uploadDocumentRepository, never()).findByReferenceNumber(anyString());
    }
}
