package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileResponse;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FiledDocumentsResponse;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities.UploadDocument;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.repositories.UploadDocumentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.BillCostDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.BillCost;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Documents;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionDocumentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionNatureRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AppealDetailsRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.BillCostRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.ApplicationDetailsRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.RemarkRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CivilAppealFiledEvent;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CivilApplicationFiledEvent;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CivilBillOfCostFiledEvent;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.AppealCaseDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CaseAdmissionDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CaseBillOfCostDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CaseComplainantDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CaseLegalPractitionerDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CivilApplicationDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.DocumentFileReference;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service.CivilAdmissionService;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service.CivilCasePartiesService;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service.CivilEFilingServiceImpl;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service.CivilLagalPractitionerService;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Application, appeal and bill of cost take uploaded files by reference number, like the plaint. */
@ExtendWith(MockitoExtension.class)
class FilingUploadedFilesTest {

    @Mock private CivilAdmissionService civilAdmissionService;
    @Mock private RemarkRepository remarkRepository;
    @Mock private CivilCasePartiesService civilCasePartiesService;
    @Mock private CivilLagalPractitionerService civilLagalPractitionerService;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private ApplicationDetailsRepository applicationDetailRepository;
    @Mock private AdmissionNatureRepository admissionNatureRepository;
    @Mock private AppealDetailsRepository appealDetailsRepository;
    @Mock private AdmissionRepository admissionRepository;
    @Mock private BillCostRepository billCostRepository;
    @Mock private UploadDocumentRepository uploadDocumentRepository;
    @Mock private AdmissionDocumentRepository admissionDocumentRepository;

    @InjectMocks
    private CivilEFilingServiceImpl service;

    private static final List<DocumentFileReference> FILES = List.of(new DocumentFileReference("DOC-1", "Grounds"));

    private Admission draftAdmission() {
        Admission admission = new Admission();
        admission.setLabel(Labels.DRAFT);
        admission.setReferenceNumber("ADM-1");
        return admission;
    }

    private void uploadExists() {
        UploadDocument upload = new UploadDocument();
        upload.setReferenceNumber("DOC-1");
        upload.setFileName("DOC-1.pdf");
        upload.setFilePath("/others/DOC-1.pdf");
        when(uploadDocumentRepository.findByReferenceNumber("DOC-1")).thenReturn(Optional.of(upload));
    }

    private static <T> T captureEvent(ApplicationEventPublisher publisher, Class<T> type) {
        ArgumentCaptor<Object> event = ArgumentCaptor.forClass(Object.class);
        verify(publisher).publishEvent(event.capture());
        assertThat(event.getValue()).isInstanceOf(type);
        return type.cast(event.getValue());
    }

    private void assertFiled(Admission admission, FiledDocumentsResponse documents) {
        ArgumentCaptor<Documents> linked = ArgumentCaptor.forClass(Documents.class);
        verify(admissionDocumentRepository).save(linked.capture());
        assertThat(linked.getValue().getAdmission()).isSameAs(admission);
        assertThat(linked.getValue().getName()).isEqualTo("Grounds");
        assertThat(linked.getValue().getFile()).isEqualTo("DOC-1.pdf");

        assertThat(admission.getLabel()).isEqualTo(Labels.NEW);
        assertThat(documents.getReferenceNumber()).isEqualTo("ADM-1");
        assertThat(documents.getFiles()).extracting(FileResponse::getReferenceNumber).containsExactly("DOC-1");
    }

    // ---------- application ----------

    private static CivilApplicationDto application() {
        CivilApplicationDto dto = new CivilApplicationDto();
        dto.setAdmission(new CaseAdmissionDto());
        dto.setComplainant(List.of(new CaseComplainantDto()));
        dto.setRespondent(List.of());
        dto.setLegalPractitioner(List.of(new CaseLegalPractitionerDto()));
        dto.setFiles(FILES);
        return dto;
    }

    @Test
    void applicationAttachesFilesAndSendsDocuments() {
        uploadExists();
        Admission admission = draftAdmission();
        when(civilAdmissionService.admissionApplicationServiceMethod(any())).thenReturn(admission);

        service.applicationCase(application());

        assertFiled(admission, captureEvent(eventPublisher, CivilApplicationFiledEvent.class).filedDocuments());
    }

    @Test
    void applicationWithUnknownFileIsRejectedAsValidationError() {
        when(uploadDocumentRepository.findByReferenceNumber("DOC-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.applicationCase(application()))
                .isInstanceOf(JotException.class)
                .hasMessage("Uploaded file DOC-1 not found")   // not wrapped as "Error filing case: ..."
                .extracting(e -> ((JotException) e).getRespEnum()).isEqualTo(ResponseEnum.VALIDATION_ERROR);
        verify(civilAdmissionService, never()).admissionApplicationServiceMethod(any());
    }

    // ---------- appeal ----------

    private static AppealCaseDto appeal() {
        AppealCaseDto dto = new AppealCaseDto();
        dto.setAdmission(new CaseAdmissionDto());
        dto.setComplainant(List.of(new CaseComplainantDto()));
        dto.setRespondent(List.of());
        dto.setLegalPractitioner(List.of(new CaseLegalPractitionerDto()));
        dto.setFiles(FILES);
        return dto;
    }

    @Test
    void appealAttachesFilesAndSendsDocuments() {
        uploadExists();
        Admission admission = draftAdmission();
        when(civilAdmissionService.AppealsServiceMethod(any())).thenReturn(admission);

        service.appealCase(appeal());

        assertFiled(admission, captureEvent(eventPublisher, CivilAppealFiledEvent.class).filedDocuments());
    }

    @Test
    void appealWithUnknownFileIsRejectedAsValidationError() {
        when(uploadDocumentRepository.findByReferenceNumber("DOC-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.appealCase(appeal()))
                .hasMessage("Uploaded file DOC-1 not found")
                .extracting(e -> ((JotException) e).getRespEnum()).isEqualTo(ResponseEnum.VALIDATION_ERROR);
        verify(civilAdmissionService, never()).AppealsServiceMethod(any());
    }

    // ---------- bill of cost ----------

    private static CaseBillOfCostDto billOfCost() {
        CaseBillOfCostDto dto = new CaseBillOfCostDto();
        dto.setAdmission(new CaseAdmissionDto());
        dto.setComplainant(List.of(new CaseComplainantDto()));
        dto.setRespondent(List.of());
        dto.setLegalPractitioner(List.of(new CaseLegalPractitionerDto()));
        dto.setFiles(FILES);
        return dto;
    }

    @Test
    void billOfCostAttachesFilesAndSendsDocuments() {
        uploadExists();
        Admission admission = draftAdmission();
        when(civilAdmissionService.admissionBillOfCostServiceMethod(any())).thenReturn(admission);
        // addOrUpdateCaseBillCost looks the admission up again, by uuid, before handling the bills
        when(admissionRepository.findByUuid(admission.getUuid())).thenReturn(Optional.of(admission));

        service.billOfCost(billOfCost());

        assertFiled(admission, captureEvent(eventPublisher, CivilBillOfCostFiledEvent.class).filedDocuments());
    }

    @Test
    void billOfCostSavesEachBillAgainstTheAdmissionFoundByUuid() {
        uploadExists();
        Admission admission = draftAdmission();
        when(civilAdmissionService.admissionBillOfCostServiceMethod(any())).thenReturn(admission);
        when(admissionRepository.findByUuid(admission.getUuid())).thenReturn(Optional.of(admission));
        CaseBillOfCostDto dto = billOfCost();
        BillCostDto bill = new BillCostDto();
        bill.setParticular("Court fees");
        dto.setBills(List.of(bill));

        service.billOfCost(dto);

        ArgumentCaptor<BillCost> saved = ArgumentCaptor.forClass(BillCost.class);
        verify(billCostRepository).save(saved.capture());
        assertThat(saved.getValue().getAdmission()).isSameAs(admission);
        assertThat(saved.getValue().getParticular()).isEqualTo("Court fees");
        verify(admissionRepository, never()).findById(any());
    }

    @Test
    void billOfCostWithFileUsedByAnotherCaseIsRejectedAsValidationError() {
        uploadExists();
        when(admissionDocumentRepository.existsByFile("DOC-1.pdf")).thenReturn(true);

        assertThatThrownBy(() -> service.billOfCost(billOfCost()))
                .hasMessage("File DOC-1 is already attached to another case")
                .extracting(e -> ((JotException) e).getRespEnum()).isEqualTo(ResponseEnum.VALIDATION_ERROR);
        verify(civilAdmissionService, never()).admissionBillOfCostServiceMethod(any());
    }
}
