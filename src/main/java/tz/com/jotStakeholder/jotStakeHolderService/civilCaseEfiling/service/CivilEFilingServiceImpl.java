package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileResponse;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FiledDocumentsResponse;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities.UploadDocument;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.repositories.UploadDocumentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.BillCostDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.*;
import tz.com.jotStakeholder.jotStakeHolderService.Events.*;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.repository.InstitutionCodeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.service.CodeValidationCheck;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.entities.ExecutionMode;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.repository.ExecutionModeRepository;

import java.time.LocalDate;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class CivilEFilingServiceImpl implements CivilEFilingService {


    private final CivilAdmissionService civilAdmissionService;
    private final RemarkRepository remarkRepository;
    private final CivilCasePartiesService civilCasePartiesService;
    private final CivilLagalPractitionerService civilLagalPractitionerService;
    private final InstitutionCodeRepository institutionCodeRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final ApplicationDetailsRepository applicationDetailRepository;
    private final AdmissionNatureRepository admissionNatureRepository;
    private final AppealDetailsRepository appealDetailsRepository;
    private final EcmsCaseRepository ecmsCaseRepository;
    private final BillCostRepository billCostRepository;
    private final AdmissionRepository admissionRepository;
    private final CivilRepository civilRepository;
    private final ExecutionModeRepository executionModeRepository;
    private final AdmissionExecutionModeRepository admissionExecutionModeRepository;
    private final CodeValidationCheck codeValidationCheck;
    private final UploadDocumentRepository uploadDocumentRepository;
    private final AdmissionDocumentRepository admissionDocumentRepository;


    @Override
    public Admission plaintCase(CivilPlaintDto civilPlaintDto) {
//        validateApiKey(civilPlaintDto.apiKey);
        if(!codeValidationCheck.isCodeValid(civilPlaintDto.getAdmission().getApiKey())){
            throw new JotException("The institution Api Key given is inactive or there is no Api Key");
        };

        // Check the uploaded files before anything is saved
        List<UploadDocument> uploadedFiles = findUploadedFiles(civilPlaintDto.getFiles());

        try {
            Admission admission = civilAdmissionService.admissionPlaintServiceMethod(civilPlaintDto);
            FiledDocumentsResponse filedDocuments =
                    fileUploadedDocuments(civilPlaintDto.getFiles(), uploadedFiles, admission);
            civilCasePartiesService.addOrUpdateCaseComplainants(civilPlaintDto.getComplainant(), admission, null);
            civilCasePartiesService.addOrUpdateCaseRespondents(civilPlaintDto.getRespondent(), admission, null);
            civilLagalPractitionerService.addOrUpdateCaseLegalRepresentatives(civilPlaintDto.getLegalPractitioner(), admission);

            Remark remark = new Remark();
            remark.setUuid(UUID.randomUUID());
            remark.setAdmission(admission);
            remark.setReason("For Filing Civil Plaint Admission");
            remark.setDate(LocalDate.now());
            remark.setCreatedBy("SYSTEM");
            remarkRepository.save(remark);

            civilPlaintDto.getAdmission().setReferenceNo(admission.getReferenceNumber());

            // Plaint and its documents are sent to Kafka only after the transaction commits
            eventPublisher.publishEvent(new CivilPlaintFiledEvent(civilPlaintDto, filedDocuments));

            return admission;

        } catch (JotException e) {
            throw e;
        } catch (Exception e) {
            log.error("[CivilEFilingServiceImpl.plaintCase] Error filing case", e);
            throw new JotException("Error filing case");
        }
    }


    /**
     * Looks up each referenced upload. Fails if a reference is unknown, deleted, listed twice, or
     * already attached to another case.
     */
    private List<UploadDocument> findUploadedFiles(List<DocumentFileReference> files) {
        Set<String> seen = new HashSet<>();
        List<UploadDocument> uploads = new ArrayList<>();
        for (DocumentFileReference file : files) {
            String reference = file.getReferenceNumber().trim();
            if (!seen.add(reference)) {
                throw new JotException("File " + reference + " is listed more than once", ResponseEnum.VALIDATION_ERROR);
            }
            UploadDocument upload = uploadDocumentRepository.findByReferenceNumber(reference)
                    .filter(u -> u.getDeletedAt() == null)
                    .orElseThrow(() -> new JotException("Uploaded file " + reference + " not found",
                            ResponseEnum.VALIDATION_ERROR));
            if (admissionDocumentRepository.existsByFile(upload.getFileName())) {
                throw new JotException("File " + reference + " is already attached to another case",
                        ResponseEnum.VALIDATION_ERROR);
            }
            uploads.add(upload);
        }
        return uploads;
    }

    /**
     * Links each upload to the admission and moves it from DRAFT to NEW, since the documents came with
     * the filing instead of a separate upload. Returns the list sent on admission-documents-topic.
     */
    private FiledDocumentsResponse fileUploadedDocuments(List<DocumentFileReference> files, List<UploadDocument> uploads,
                                                         Admission admission) {
        FiledDocumentsResponse response = new FiledDocumentsResponse();
        response.setReferenceNumber(admission.getReferenceNumber());

        for (int i = 0; i < uploads.size(); i++) {
            UploadDocument upload = uploads.get(i);
            String name = files.get(i).getName();

            Documents documents = new Documents();
            documents.setAdmission(admission);
            documents.setName(name != null && !name.isBlank() ? name
                    : upload.getOriginalName() != null ? upload.getOriginalName() : upload.getFileName());
            documents.setPath(upload.getFilePath());
            documents.setFile(upload.getFileName());
            documents.setCreatedBy("SYSTEM");
            admissionDocumentRepository.save(documents);

            response.getFiles().add(new FileResponse(
                    documents.getName(), upload.getReferenceNumber(), upload.getFilePath(), upload.getFileName()));
        }

        admission.setLabel(Labels.NEW);
        admissionRepository.save(admission);
        return response;
    }

    @Override
    public Admission applicationCase(CivilApplicationDto applicationDto) {
        //        validateApiKey(civilApplicationDto.apiKey);

        // Check the uploaded files before anything is saved (outside the try, so it stays a 400)
        List<UploadDocument> uploadedFiles = findUploadedFiles(applicationDto.getFiles());

        try {
            Admission admission;
            FiledDocumentsResponse filedDocuments;

            if (applicationDto.getAdmission() == null) {
                log.info("Starting application case processing for Admission");
                return null;
            } else {

                if (applicationDto.getAdmission() == null) {
                    throw new JotException("Admission details must be provided.");
                }

                if (applicationDto.getComplainant().isEmpty() && applicationDto.getRespondent().isEmpty()) {
                    throw new JotException("At least one complainant or respondent must be provided.");
                }

                if (applicationDto.getLegalPractitioner().isEmpty()) {
                    throw new JotException("At least one legal practitioner must be provided.");
                }

                if (applicationDto.getCaseReference() != null) {
                    Optional<EcmsCases> details = ecmsCaseRepository.findByCaseReference(applicationDto.getCaseReference());
                    if (details.isEmpty()) {
                        throw new JotException("Case with reference number: " + applicationDto.getCaseReference() + " does not exist");
                    }
                }

                admission = civilAdmissionService.admissionApplicationServiceMethod(applicationDto);
                filedDocuments = fileUploadedDocuments(applicationDto.getFiles(), uploadedFiles, admission);
                civilCasePartiesService.addOrUpdateCaseComplainants(applicationDto.getComplainant(), admission, null);
                civilCasePartiesService.addOrUpdateCaseRespondents(applicationDto.getRespondent(), admission, null);
                civilLagalPractitionerService.addOrUpdateCaseLegalRepresentatives(applicationDto.getLegalPractitioner(), admission);

                boolean hasExistingComplainants =
                        applicationDto.getExistingComplainants() != null
                                && applicationDto.getExistingComplainants().getComplainantUuids().get(0).getUuid() != null
                                && !applicationDto.getExistingComplainants().getComplainantUuids().isEmpty();

                boolean hasExistingRespondents =
                        applicationDto.getExistingRespondents() != null
                                && applicationDto.getExistingRespondents().getRespondentUuids().get(0).getUuid() != null
                                && !applicationDto.getExistingRespondents().getRespondentUuids().isEmpty();


                if (hasExistingComplainants || hasExistingRespondents) {
                    civilCasePartiesService.saveExistingParties(applicationDto, admission);
                }

                ApplicationDetail applicationDetail = new ApplicationDetail();
                applicationDetail.setUuid(UUID.randomUUID());
                applicationDetail.setAdmission(admission);
                applicationDetail.setCaseReference(applicationDto.getCaseReference() != null ? admission.getCaseReference() : null);
                applicationDetail.setEnablingLaw(applicationDto.getEnablingLaw());
                applicationDetail.setOathParticular(applicationDto.getOathParticular());
                applicationDetail.setCreatedBy("SYSTEM");
                applicationDetailRepository.save(applicationDetail);

                Remark remark = new Remark();
                remark.setUuid(UUID.randomUUID());
                remark.setAdmission(admission);
                remark.setReason("For Filing Civil Application Admission");
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);

            }

            CaseAdmissionDto admissionDto = applicationDto.getAdmission();
            admissionDto.setReferenceNo(admission.getReferenceNumber());
            admissionDto.setCourtSubmissionUuid(admission.getCourtSubmissionUuid());
            admissionDto.setCourtUuid(admission.getCourtUuid());
            admissionDto.setCaseSubtypeUuid(admission.getCaseSubtypeUuid());

            List<AdmissionNature> admissionNature = admissionNatureRepository.findByAdmissionId(admission.getId());
            List<CaseAdmissionNatureDto> natureDtos = new ArrayList<>();
            for (AdmissionNature nature : admissionNature) {
                log.info("Admission Nature: " + nature.getNature().getId() + " - " + nature.getNature().getName());
                CaseAdmissionNatureDto natureDto = new CaseAdmissionNatureDto();
                natureDto.setNatureUuid(nature.getUuid());
                natureDtos.add(natureDto);
                admissionDto.setNature(natureDtos);
            }


            eventPublisher.publishEvent(new CivilApplicationFiledEvent(applicationDto, filedDocuments));


            return admission;

        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }

    @Override
    public Admission appealCase(AppealCaseDto appealCaseDto) {
        // Check the uploaded files before anything is saved (outside the try, so it stays a 400)
        List<UploadDocument> uploadedFiles = findUploadedFiles(appealCaseDto.getFiles());

        try {
            Admission admission;
            FiledDocumentsResponse filedDocuments;

            if (appealCaseDto.getAdmission() == null) {
                log.info("Starting application case processing for Admission");
                return null;
            } else {

                if (appealCaseDto.getAdmission() == null) {
                    throw new JotException("Admission details must be provided.");
                }

                if (appealCaseDto.getComplainant().isEmpty() && appealCaseDto.getRespondent().isEmpty()) {
                    throw new JotException("At least one complainant or respondent must be provided.");
                }

                if (appealCaseDto.getLegalPractitioner().isEmpty()) {
                    throw new JotException("At least one legal practitioner must be provided.");
                }

                admission = civilAdmissionService.AppealsServiceMethod(appealCaseDto);
                filedDocuments = fileUploadedDocuments(appealCaseDto.getFiles(), uploadedFiles, admission);
                civilCasePartiesService.addOrUpdateCaseComplainants(appealCaseDto.getComplainant(), admission, null);
                civilCasePartiesService.addOrUpdateCaseRespondents(appealCaseDto.getRespondent(), admission, null);
                civilLagalPractitionerService.addOrUpdateCaseLegalRepresentatives(appealCaseDto.getLegalPractitioner(), admission);

                AppealDetail appealDetail = new AppealDetail();
                appealDetail.setUuid(UUID.randomUUID());
                appealDetail.setAdmission(admission);
//                appealDetail.setCivilId(civilOptional.get().getId());
                appealDetail.setCaseReference(appealCaseDto.getCaseReference() != null ? admission.getCaseReference() : null);
                appealDetail.setReason(appealCaseDto.getGroundOfAppeal());
                appealDetail.setCreatedBy("SYSTEM");
                appealDetailsRepository.save(appealDetail);


                Remark remark = new Remark();
                remark.setUuid(UUID.randomUUID());
                remark.setAdmission(admission);
                remark.setReason("For Filing Appeal Decision Admission");
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);

            }

            CaseAdmissionDto admissionDto = appealCaseDto.getAdmission();
            admissionDto.setReferenceNo(admission.getReferenceNumber());


            eventPublisher.publishEvent(new CivilAppealFiledEvent(appealCaseDto, filedDocuments));

            return admission;

        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }

    @Override
    public Admission billOfCost(@Valid CaseBillOfCostDto billOfCostDto) {
        // Check the uploaded files before anything is saved (outside the try, so it stays a 400)
        List<UploadDocument> uploadedFiles = findUploadedFiles(billOfCostDto.getFiles());

        try {
            Admission admission;
            FiledDocumentsResponse filedDocuments;

            if (billOfCostDto.getAdmission() == null) {
                log.info("Starting application case processing for Admission");
                return null;
            } else {

                if (billOfCostDto.getAdmission() == null) {
                    throw new JotException("Admission details must be provided.");
                }

                if (billOfCostDto.getComplainant().isEmpty() && billOfCostDto.getRespondent().isEmpty()) {
                    throw new JotException("At least one complainant or respondent must be provided.");
                }

                if (billOfCostDto.getLegalPractitioner().isEmpty()) {
                    throw new JotException("At least one legal practitioner must be provided.");
                }



                admission = civilAdmissionService.admissionBillOfCostServiceMethod(billOfCostDto);
                filedDocuments = fileUploadedDocuments(billOfCostDto.getFiles(), uploadedFiles, admission);
                civilCasePartiesService.addOrUpdateCaseComplainants(billOfCostDto.getComplainant(), admission, null);
                civilCasePartiesService.addOrUpdateCaseRespondents(billOfCostDto.getRespondent(), admission, null);
                civilLagalPractitionerService.addOrUpdateCaseLegalRepresentatives(billOfCostDto.getLegalPractitioner(), admission);
                addOrUpdateCaseBillCost(billOfCostDto.getBills(), admission);
                Remark remark = new Remark();
                remark.setUuid(UUID.randomUUID());
                remark.setAdmission(admission);
                remark.setReason("For Filing Bill of Cost Admission");
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);

            }

            CaseAdmissionDto admissionDto = billOfCostDto.getAdmission();
            admissionDto.setReferenceNo(admission.getReferenceNumber());

            eventPublisher.publishEvent(new CivilBillOfCostFiledEvent(billOfCostDto, filedDocuments));

            return admission;

        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }

    @Override
    public Admission civilExecution(@Valid CivilExecutionDto civilExecutionDto) {
        try {
            Admission admission;

            if (civilExecutionDto.getAdmission() == null) {
                log.info("Starting application case processing for Admission");
                return null;
            } else {

                if (civilExecutionDto.getAdmission() == null) {
                    throw new JotException("Admission details must be provided.");
                }

                if (civilExecutionDto.getComplainant().isEmpty() && civilExecutionDto.getRespondent().isEmpty()) {
                    throw new JotException("At least one complainant or respondent must be provided.");
                }

                if (civilExecutionDto.getLegalPractitioner().isEmpty()) {
                    throw new JotException("At least one legal practitioner must be provided.");
                }


                admission = civilAdmissionService.admissionExecutionServiceMethod(civilExecutionDto);
                civilCasePartiesService.addOrUpdateCaseComplainants(civilExecutionDto.getComplainant(), admission, null);
                civilCasePartiesService.addOrUpdateCaseRespondents(civilExecutionDto.getRespondent(), admission, null);
                civilLagalPractitionerService.addOrUpdateCaseLegalRepresentatives(civilExecutionDto.getLegalPractitioner(), admission);
                addOrUpdateCaseExecution(civilExecutionDto.getExecution(), admission);
                Remark remark = new Remark();
                remark.setUuid(UUID.randomUUID());
                remark.setAdmission(admission);
                remark.setReason("For Filing Execution Admission");
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);

            }

            CaseAdmissionDto admissionDto = civilExecutionDto.getAdmission();
            admissionDto.setReferenceNo(admission.getReferenceNumber());

            eventPublisher.publishEvent(new CivilExecutionFiledEvent(civilExecutionDto));

            return admission;

        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }

//    private void validateApiKey(String apiKey) {
//        if (apiKey == null || apiKey.isBlank() || institutionCodeRepository.findByApiKeyAndActiveAndApprovedByNotNull(null,).isEmpty()) {
//            throw new JotException("Invalid or inactive API key", ResponseEnum.AUTH_ERROR);
//        }
//    }


    @Transactional
    public void addOrUpdateCaseBillCost(List<BillCostDto> dtos, Admission admission) {

        if (admission.getUuid() == null) {
            throw new JotException("Admission UUID cannot be null");
        }
        // Admission ids are Long (BaseModel); the UUID is a separate column, so look it up by uuid
        Admission persistedAdmission = admissionRepository.findByUuid(admission.getUuid())
                .orElseThrow(() -> new JotException("Admission not found for UUID: " + admission.getUuid()));

        if (dtos == null || dtos.isEmpty()) {
            return;
        }

        for (int i = 0; i < dtos.size(); i++) {
            BillCostDto dto = dtos.get(i);
            BillCost billCost = new BillCost();
            billCost.setUuid(UUID.randomUUID());
            billCost.setAttendanceDate(LocalDate.now());
            billCost.setAdmission(persistedAdmission);
            billCost.setAmount(dto.getAmount());
            billCost.setStatus(true);
            billCost.setParticular(dto.getParticular());
            billCost.setCreatedBy("SYSTEM");
            BillCost saved = billCostRepository.save(billCost);

        }
    }



    @Transactional
    public void addOrUpdateCaseExecution(List<ExecutionDto> dtos, Admission admission) {

        if (admission == null || admission.getUuid() == null) {
            throw new JotException("Admission UUID cannot be null");
        }

        // Admission ids are Long (BaseModel); the UUID is a separate column, so look it up by uuid
        Admission persistedAdmission = admissionRepository.findByUuid(admission.getUuid()).orElseThrow(() -> new JotException(
                        "Admission not found for UUID: " + admission.getUuid()
                ));

        if (dtos == null || dtos.isEmpty()) {
            return;
        }

        for (ExecutionDto dto : dtos) {

            if (dto == null || dto.getExecutionId() == null) {
                throw new JotException("Execution ID cannot be null");
            }

//            ExecutionMode mode = executionModeRepository.findByUuid(UUID.fromString(dto.getExecutionId())).orElseThrow(() -> new JotException(
//                            "Execution mode not found for ID: " + dto.getExecutionId()
//                    ));

            AdmissionExecutionMode billCost = new AdmissionExecutionMode();
            billCost.setUuid(UUID.randomUUID());
            billCost.setAdmission(persistedAdmission);
            billCost.setExecutionMode(null);
            billCost.setCreatedBy("SYSTEM");

            admissionExecutionModeRepository.save(billCost);
        }
    }

}
