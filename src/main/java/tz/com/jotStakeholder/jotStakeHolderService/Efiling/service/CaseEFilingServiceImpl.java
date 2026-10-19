package tz.com.jotStakeholder.jotStakeHolderService.Efiling.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileResponse;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FiledReplyDocumentsResponse;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities.Upload;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.repositories.UploadRepository;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services.utils.Utils;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.*;
import tz.com.jotStakeholder.jotStakeHolderService.Events.AdmissionEventPublisher;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CaseAdmissionEventPublisher;
import tz.com.jotStakeholder.jotStakeHolderService.FeignClientService.EfilingFeignClient;
import tz.com.jotStakeholder.jotStakeHolderService.config.DocumentTypeFolderConfig;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.EsbRequestService;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto.CoaCaseDecisionDto;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto.VerifiedEsbRequestDto;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.DocumentType;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.PartyRole;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.CaseFiledProducer;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.entities.ApplicationType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.repository.ApplicationTypeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.entities.CaseSubType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.repository.CaseSubTypeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.entities.CourtExemption;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.repository.CourtExemptionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.entities.CourtSubmission;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.repository.CourtSubmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.entities.SubmissionTypes;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.repository.SubmissionTypeRepository;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class CaseEFilingServiceImpl implements CaseEFilingService {


    private final AdmissionService admissionService;
    private final RemarkRepository remarkRepository;
    private final CasePartiesService casePartiesService;
    private final LagalPractitionerService lagalPractitionerService;
    private final CaseAdmissionEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;
    private AdmissionEventPublisher publisher;
    private final CaseFiledProducer caseFiledProducer;
    private final CivilRepository civilRepository;
    private final AdmissionRepository admissionRepository;
    private final ReplySubmissionRepository replySubmissionRepository;
    private final SubmissionTypeRepository submissionTypeRepository;
    private final CourtExemptionRepository courtExemptionRepository;
    private final CaseExemptionRepository caseExemptionRepository;
    private final ApplicationDetailsRepository applicationDetailRepository;
    private final AppealDetailsRepository appealDetailRepository;
    private final BillCostRepository billCostRepository;
    private final AppealTribunalRepository appealTribunalRepository;
    private final UploadRepository uploadRepository;
    private final AdmissionDocumentRepository admissionDocumentRepository;
    private final ReplyDocumentRepository replyDocumentRepository;
    private final DocumentTypeFolderConfig documentTypeFolderConfig;
    private final EfilingFeignClient efilingFeignClient;
    private final EcmsCaseRepository ecmsCaseRepository;
    private final MemorandumAppealRepository memorandumAppealRepository;
    private final AppealNoticeRepository appealNoticeRepository;
    private final AppealAffidavitRepository appealAffidavitRepository;
    private final UserProfileService userProfileService;
    private final AdmissionNatureRepository admissionNatureRepository;
    private final CourtSubmissionRepository courtSubmissionRepository;
    private final CaseSubTypeRepository caseSubTypeRepository;
    private final GovEsbHelper5 govEsbHelper;
    private final EsbRequestService esbRequestService;
    private final ApplicationTypeRepository applicationTypeRepository;
    private final NoticeApplicationRepository noticeApplicationRepository;
    private final ComplainantRepository complainantRepository;
    private final RespondentRepository respondentRepository;

    private static final Map<String, String> mimeTypesMap = new HashMap<>();
    private static final Map<String, String> fileExtenstionsMap = new HashMap<>();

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
    public Admission applicationCase(ApplicationDto applicationDto) {

        try {
            Admission admission;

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

                admission = admissionService.admissionServiceMethod(applicationDto);
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission, null);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission, null);

                boolean hasExistingComplainants =
                        applicationDto.getExistingComplainants() != null
                                && applicationDto.getExistingComplainants().getComplainantUuids().get(0).getUuid() != null
                                && !applicationDto.getExistingComplainants().getComplainantUuids().isEmpty();

                boolean hasExistingRespondents =
                        applicationDto.getExistingRespondents() != null
                                && applicationDto.getExistingRespondents().getRespondentUuids().get(0).getUuid() != null
                                && !applicationDto.getExistingRespondents().getRespondentUuids().isEmpty();


                if (hasExistingComplainants || hasExistingRespondents) {
                    casePartiesService.saveExistingParties(applicationDto, admission);
                }

                lagalPractitionerService.addOrUpdateLegalRepresentatives(applicationDto.getLegalPractitioner(), admission);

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
                remark.setReason("For Filing Petition Admission");
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);

            }

            AdmissionDto admissionDto = applicationDto.getAdmission();
            admissionDto.setReferenceNumber(admission.getReferenceNumber());
            admissionDto.setCourtSubmissionIdLong(admission.getCourtSubmissionId());
            admissionDto.setCourtIdLong(admission.getCourtId());
            admissionDto.setCaseSubtypeIdLong(admission.getCaseSubtypeId());

            List<AdmissionNature> admissionNature = admissionNatureRepository.findByAdmissionId(admission.getId());
            List<AdmissionNatureDto> natureDtos = new ArrayList<>();
            for (AdmissionNature nature : admissionNature) {
                log.info("Admission Nature: " + nature.getNature().getId() + " - " + nature.getNature().getName());
                AdmissionNatureDto natureDto = new AdmissionNatureDto();
                natureDto.setNatureIdLong(nature.getNature().getNatureId());
                natureDto.setNatureId(nature.getNature().getUuid().toString());
                natureDtos.add(natureDto);
                admissionDto.setNature(natureDtos);
            }


            caseFiledProducer.sendApplicationCase(applicationDto);

            return admission;

        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }

    @Override
    public String civilApplication(String esbBody) throws Exception {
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
            // Mapping applicationDto with esbBody to get details
            ApplicationDto applicationDto =
                    jsonMapper.treeToValue(
                            esbBodyNode,
                            ApplicationDto.class
                    );

            Admission admission;
            if (applicationDto.getAdmission() == null) {
                log.info("Starting application case processing for Admission");
                return null;
            } else {

                if (applicationDto.getAdmission() == null) {
                    return govEsbHelper.failureResponse(null, "Admission details must be provided.", "json");
                }

                if (applicationDto.getComplainant().isEmpty() && applicationDto.getRespondent().isEmpty()) {
                    return govEsbHelper.failureResponse(null, "At least one complainant or respondent must be provided.", "json");
                }

                if (applicationDto.getLegalPractitioner().isEmpty()) {
                    return govEsbHelper.failureResponse(null, "At least one legal practitioner must be provided.", "json");
                }


                if (applicationDto.getCaseReference() != null) {
                    Optional<EcmsCases> details = ecmsCaseRepository.findByCaseReference(applicationDto.getCaseReference());
                    if (details.isEmpty()) {
                        return govEsbHelper.failureResponse(null, "Case with reference number: " + applicationDto.getCaseReference() + " does not exist", "json");

                    }
                }

                admission = admissionService.admissionServiceMethod(applicationDto);
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission, null);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission, null);

                boolean hasExistingComplainants =
                        applicationDto.getExistingComplainants() != null && applicationDto.getExistingComplainants().getComplainantUuids().get(0).getUuid() != null;

                boolean hasExistingRespondents =
                        applicationDto.getExistingRespondents() != null && applicationDto.getExistingRespondents().getRespondentUuids().get(0).getUuid() != null;


                if (hasExistingComplainants || hasExistingRespondents) {
                    casePartiesService.saveExistingParties(applicationDto, admission);
                }

                lagalPractitionerService.addOrUpdateLegalRepresentatives(applicationDto.getLegalPractitioner(), admission);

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
                remark.setReason("For Filing Petition Admission");
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);

            }

            AdmissionDto admissionDto = applicationDto.getAdmission();
            admissionDto.setReferenceNumber(admission.getReferenceNumber());
            admissionDto.setCourtSubmissionIdLong(admission.getCourtSubmissionId());
            admissionDto.setCourtIdLong(admission.getCourtId());
            admissionDto.setCaseSubtypeIdLong(admission.getCaseSubtypeId());

            List<AdmissionNature> admissionNature = admissionNatureRepository.findByAdmissionId(admission.getId());
            List<AdmissionNatureDto> natureDtos = new ArrayList<>();
            for (AdmissionNature nature : admissionNature) {
                log.info("Admission Nature: " + nature.getNature().getId() + " - " + nature.getNature().getName());
                AdmissionNatureDto natureDto = new AdmissionNatureDto();
                natureDto.setNatureIdLong(nature.getNature().getNatureId());
                natureDto.setNatureId(nature.getNature().getUuid().toString());
                natureDtos.add(natureDto);
                admissionDto.setNature(natureDtos);
            }

            caseFiledProducer.sendApplicationCase(applicationDto);
            // create a response body to send to producer
            ObjectNode data = jsonMapper.createObjectNode();
            data.put("caseCode", admission.getUuid().toString());
            data.put("message", "Case filed successfully Please Upload Documents");
            ObjectNode body = jsonMapper.createObjectNode();
            body.set("data", data);
            String esbResponse = jsonMapper.writeValueAsString(body);
            return govEsbHelper.successResponse(esbResponse, "json");

        } catch (Exception e) {
            return govEsbHelper.failureResponse(null, "Error filing case: " + e.getMessage(), "json");
        }
    }


    @Override
    @Transactional
    public Admission finalDecisionAppeal(AppealFinalDecisionDto applicationDto) {
        try {
            Admission admission;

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

//                Optional<Civil> civilOptional = civilRepository.findByReferenceAndLabel(applicationDto.getAppealReference(), Labels.DECIDED);

//                if(civilOptional.isEmpty()){
//                    throw new JotException("Civil Case with Reference {} does not exist: " + applicationDto.getAppealReference());
//                }
//
//                if(Labels.DECIDED != civilOptional.get().getLabel()){
//                    throw new JotException("Only decided cases can be appealed. Case Reference: " + applicationDto.getAppealReference());
//                }


                admission = admissionService.admissionAppealsServiceMethod(applicationDto);
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission, null);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission, null);
                lagalPractitionerService.addOrUpdateLegalRepresentatives(applicationDto.getLegalPractitioner(), admission);

                AppealDetail appealDetail = new AppealDetail();
                appealDetail.setUuid(UUID.randomUUID());
                appealDetail.setAdmission(admission);
//                appealDetail.setCivilId(civilOptional.get().getId());
                appealDetail.setCaseReference(applicationDto.getAppealReference());
                appealDetail.setReason(applicationDto.getGroundOfAppeal());
                appealDetail.setCreatedBy("SYSTEM");
                appealDetailRepository.save(appealDetail);


                Remark remark = new Remark();
                remark.setUuid(UUID.randomUUID());
                remark.setAdmission(admission);
                remark.setReason("For Filing Appeal Decision Admission");
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);

            }

            AdmissionDto admissionDto = applicationDto.getAdmission();
            admissionDto.setReferenceNumber(admission.getReferenceNumber());

            caseFiledProducer.sendAppealCase(applicationDto);


            return admission;

        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Admission interlocutoryAppeal(AppealFinalDecisionDto applicationDto) {
        try {
            Admission admission;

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

//                Optional<Civil> civilOptional = civilRepository.findByReferenceAndLabel(applicationDto.getAppealReference(), Labels.PENDING);
//
//                if(civilOptional.isEmpty()){
//                    throw new JotException("Civil Case with Reference {} does not exist: " + applicationDto.getAppealReference());
//                }
//
//                if(Labels.PENDING != civilOptional.get().getLabel()){
//                    throw new JotException("Only decided cases can be appealed. Case Reference: " + applicationDto.getAppealReference());
//                }

                admission = admissionService.admissionAppealsServiceMethod(applicationDto);
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission, null);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission, null);
                lagalPractitionerService.addOrUpdateLegalRepresentatives(applicationDto.getLegalPractitioner(), admission);

                AppealDetail appealDetail = new AppealDetail();
                appealDetail.setUuid(UUID.randomUUID());
                appealDetail.setAdmission(admission);
//                appealDetail.setCivilId(civilOptional.get().getId());
//                appealDetail.setCaseReference(applicationDto.getAppealReference());
                appealDetail.setReason(applicationDto.getGroundOfAppeal());
                appealDetail.setCreatedBy("SYSTEM");
                appealDetailRepository.save(appealDetail);


                Remark remark = new Remark();
                remark.setUuid(UUID.randomUUID());
                remark.setAdmission(admission);
                remark.setReason("For Filing Petition Interlocutory Appeal  Admission");
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);

            }

            AdmissionDto admissionDto = applicationDto.getAdmission();
            admissionDto.setReferenceNumber(admission.getReferenceNumber());

            caseFiledProducer.sendAppealInterlocutoryCases(applicationDto);


            return admission;

        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ReplySubmission subsequentDocument(ReplySubmissionDto dto) throws JsonProcessingException {

        if (dto.getCaseReference() == null) {
            throw new JotException("Case Reference Number cannot be null");
        }

        log.info("case reference number: " + dto.getCaseReference());
        CaseDetailsDto details = fetchCaseDetailsByReference(dto.getCaseReference());
        log.info("case details: " + details.getCaseReference());
        try {

            SubmissionTypes submissionType = submissionTypeRepository.findById(dto.getSubmissionTypeId()).orElseThrow(() -> new JotException("Invalid submission type"));
            ReplySubmission reply = new ReplySubmission();
            reply.setUuid(UUID.randomUUID());
            reply.setReplyDate(LocalDate.now());
            reply.setCaseReference(details.getCaseReference());
            reply.setReplyContent(dto.getReplyContent());
            reply.setSubmissionType(submissionType);
            reply.setHasCourtFee(dto.getHasCourtFee());
//            reply.setAdmissionId(civil.getAdmissionId());
            reply.setCaseRegisterId(1L);
//            reply.setCourtId(civil.getCourtId());
            reply.setLabel(Labels.NEW);
            reply.setStatus(true);
            reply.setActive(true);
            reply.setCreatedBy("SYSTEM");
//            reply.setCaseNumber(civil.getCaseNo());

            admissionService.generateActivationCode(reply);

            ReplySubmission savedReply = replySubmissionRepository.save(reply);

            if (Boolean.FALSE.equals(dto.getHasCourtFee()) && dto.getExemptionTypeId() != null) {

                CourtExemption exemption = courtExemptionRepository.findById(dto.getExemptionTypeId()).orElseThrow(() -> new JotException("Court exemption not found"));

                CaseExemption caseExemption = new CaseExemption();
                caseExemption.setUuid(UUID.randomUUID());
                caseExemption.setReplySubmission(savedReply);
                caseExemption.setCourtExemption(exemption);
                caseExemption.setCreatedBy("SYSTEM");
                caseExemptionRepository.save(caseExemption);
            }

            FiledReplyDocumentsResponse kafkaPayload = new FiledReplyDocumentsResponse();
            kafkaPayload.setReferenceNumber(details.getCaseReference());
            kafkaPayload.setExemptionTypeId(dto.getExemptionTypeId());
            kafkaPayload.setSubmissionTypeId(dto.getSubmissionTypeId());
            kafkaPayload.setReplyContent(dto.getReplyContent());
            kafkaPayload.setHasCourtFee(dto.getHasCourtFee());
            List<FileResponse> files = new ArrayList<>();

            for (ReplyDocumentDto doc : dto.getReplyDocuments()) {

                if (doc.getFileBase64() == null) continue;

                byte[] data = Base64.getDecoder().decode(doc.getFileBase64());

                String savedFile = saveSubsequentFileToDisks(data, DocumentType.REPLY_SUBMISSION, savedReply);

                Upload upload = new Upload();
                upload.setFileName(savedFile);
                upload.setFileType(DocumentType.REPLY_SUBMISSION);
                upload.setCreatedBy("SYSTEM");
                upload.setCreatedAt(LocalDateTime.now());
                uploadRepository.save(upload);

                ReplyDocument replyDoc = new ReplyDocument();
                replyDoc.setReply(savedReply);
                replyDoc.setName(doc.getName());
                replyDoc.setPath("reply_submission/" + savedFile);
                replyDoc.setFile(savedFile);
                replyDoc.setCreatedBy("SYSTEM");

                replyDocumentRepository.save(replyDoc);
                FileResponse fr = new FileResponse();
                fr.setFileName(doc.getName());
                fr.setReferenceNumber(null);
                fr.setFilePath("reply_submission/" + savedFile);
                fr.setFile(savedFile);
                files.add(fr);
            }

            kafkaPayload.setFiles(files);

            Remark remark = new Remark();
            remark.setUuid(UUID.randomUUID());
            remark.setReason("For Filing Subsequent Documents");
            remark.setLabel(Labels.NEW);
            remark.setDate(LocalDate.now());
            remark.setCreatedBy("SYSTEM");
            remarkRepository.save(remark);

            caseFiledProducer.sendSubsequentSocument(kafkaPayload);

            return savedReply;

        } catch (Exception e) {
            throw new JotException("Error filing subsequent documents: " + e.getMessage());
        }
    }


    @Override
    @Transactional
    public Admission firstInstance(FistInstanceDto applicationDto) {
        try {
            Admission admission;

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


                admission = admissionService.admissionFirstInstanceServiceMethod(applicationDto);
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission, null);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission, null);
                lagalPractitionerService.addOrUpdateLegalRepresentatives(applicationDto.getLegalPractitioner(), admission);

                Remark remark = new Remark();
                remark.setUuid(UUID.randomUUID());
                remark.setAdmission(admission);
                remark.setReason("For Filing Petition Admission");
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);

            }

            AdmissionDto admissionDto = applicationDto.getAdmission();
            admissionDto.setReferenceNumber(admission.getReferenceNumber());

            caseFiledProducer.sendFirstInstanceCase(applicationDto);


            return admission;

        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }


    @Override
    @Transactional
    public Admission appealTribunal(AppealTribunalDto applicationDto) {
        try {
            Admission admission;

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


                admission = admissionService.admissionTribunalServiceMethod(applicationDto);
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission, null);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission, null);
                lagalPractitionerService.addOrUpdateLegalRepresentatives(applicationDto.getLegalPractitioner(), admission);


                AppealTribunal appealTribunal = new AppealTribunal();
                appealTribunal.setUuid(UUID.randomUUID());
                appealTribunal.setCaseNumber(applicationDto.getCaseNumber());
                appealTribunal.setCaseYear(applicationDto.getCaseYear());
                appealTribunal.setQuasiName(applicationDto.getQuasiName());
                appealTribunal.setCreatedBy("SYSTEM");
                appealTribunalRepository.save(appealTribunal);

                Remark remark = new Remark();
                remark.setUuid(UUID.randomUUID());
                remark.setAdmission(admission);
                remark.setReason("For Filing Petition Admission");
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);

            }

            AdmissionDto admissionDto = applicationDto.getAdmission();
            admissionDto.setReferenceNumber(admission.getReferenceNumber());
            caseFiledProducer.sendAppealTribunalCase(applicationDto);

            return admission;

        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Admission billOfCost(@Valid BillOfCostDto applicationDto) {
        try {
            Admission admission;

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


                admission = admissionService.admissionBillCostServiceMethod(applicationDto);
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission, null);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission, null);
                lagalPractitionerService.addOrUpdateLegalRepresentatives(applicationDto.getLegalPractitioner(), admission);
                addOrUpdateBillCost(applicationDto.getBills(), admission);
                Remark remark = new Remark();
                remark.setUuid(UUID.randomUUID());
                remark.setAdmission(admission);
                remark.setReason("For Filing Bill of Cost Admission");
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);

            }

            AdmissionDto admissionDto = applicationDto.getAdmission();
            admissionDto.setReferenceNumber(admission.getReferenceNumber());

            caseFiledProducer.sendBillOfCostCase(applicationDto);

            return admission;

        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }

    @Override
    public Admission plaintCase(PlaintDto applicationDto) {
        try {
            Admission admission;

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


                admission = admissionService.admissionPlainServiceMethod(applicationDto);
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission, null);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission, null);
                lagalPractitionerService.addOrUpdateLegalRepresentatives(applicationDto.getLegalPractitioner(), admission);

                Remark remark = new Remark();
                remark.setUuid(UUID.randomUUID());
                remark.setAdmission(admission);
                remark.setReason("For Filing Petition Admission");
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);

            }

            AdmissionDto admissionDto = applicationDto.getAdmission();
            admissionDto.setReferenceNumber(admission.getReferenceNumber());

            caseFiledProducer.sendPlaintCase(applicationDto);


            return admission;

        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }

    @Override
    public Documents admissionDocument(DocumentDto documentDto) {
        return null;
    }

    @Override
    @Transactional
    public CaseDetailsDto caseDetails(String caseReference) {

        Optional<EcmsCases> cachedCase = ecmsCaseRepository.findByCaseReference(caseReference);

        if (cachedCase.isPresent()) {
            return mapEntityToDto(cachedCase.get());
        }

        CaseDetailsDto details = fetchCaseDetailsByReference(caseReference);

        EcmsCases entity = mapDtoToEntity(details);
        EcmsCases savedCase = ecmsCaseRepository.save(entity);

        return mapEntityToDto(savedCase);
    }

    @Override
    public MemorandumAppeal fileMemorandumAppeal(MemorandumAppealDto applicationDto) {
        try {
            AppealNotice appealNotice = appealNoticeRepository.findByNoticeReference(applicationDto.getNoticeReference()).orElseThrow(() -> new RuntimeException("Notice with this notice reference " + applicationDto.getNoticeReference() + " not found"));
            MemorandumAppeal memorandumAppeal = memorandumAppealRepository.findByNoticeReference(applicationDto.getNoticeReference()).orElseThrow(() -> new RuntimeException("Member with this notice reference " + applicationDto.getNoticeReference() + " already exist"));
            String fullname = null;
            Long profileId = null;

            if (applicationDto.getNinNumber() != null && !applicationDto.getNinNumber().isBlank()) { // Get fullname for the personal filed memorandum

                UserDetailsBody userDetailsBody = userProfileService.extractEsbBody(
                        efilingFeignClient.getUserProfileByNidaNumber(applicationDto.getNinNumber()),
                        "Failed to get user details for nidaNumber " + applicationDto.getNinNumber()
                );

                if (userDetailsBody != null && userDetailsBody.getUserDetails() != null) {

                    UserProfileDto user = userDetailsBody.getUserDetails();

                    fullname = user.getFirstname() + " " + user.getLastname();
                    profileId = user.getProfileId();
                }
            }

            if (Boolean.FALSE.equals(applicationDto.getHasCourtFee()) && applicationDto.getCaseExemption().getExemptionTypeId() != null) { // Check exemption
                Optional<CourtExemption> courtExemption = courtExemptionRepository.findById(applicationDto.getCaseExemption().getExemptionTypeId());
                if (courtExemption.isEmpty()) {
                    throw new JotException("Invalid Court Exemption with ID: " + applicationDto.getCaseExemption().getExemptionTypeId());
                }

                CaseExemption caseExemption = new CaseExemption();
                caseExemption.setUuid(UUID.randomUUID());
                caseExemption.setMemorandumAppeal(memorandumAppeal);
                caseExemption.setCourtExemption(courtExemption.get());
                caseExemption.setCreatedBy(fullname);
                caseExemptionRepository.save(caseExemption);

            }

            MemorandumAppeal memorandumAppealToSave = new MemorandumAppeal();
            memorandumAppealToSave.setNoticeReference(applicationDto.getNoticeReference());
            memorandumAppealToSave.setGroundAppeal(applicationDto.getMemoAppealDetails().getGroundsAppeal());
            memorandumAppealToSave.setPrayer(applicationDto.getMemoAppealDetails().getPrayer());
            memorandumAppealToSave.setVerification(applicationDto.getMemoAppealDetails().getGroundVerification());
            memorandumAppealToSave.setPublished(true);
            memorandumAppealToSave.setCreatedBy(fullname);
            memorandumAppealToSave.setCaseRegisterId(1);
            memorandumAppealToSave.setLabel(Labels.DRAFT);
            memorandumAppealToSave.setCourtId(appealNotice.getCourtId());
            memorandumAppealToSave.setFeeExemption(applicationDto.getHasCourtFee());

            AppealAffidavit appealAffidavit = new AppealAffidavit();
            appealAffidavit.setEnablingLaw(applicationDto.getMemoAppealDetails().getEnablingLaw());
            appealAffidavit.setFacts(applicationDto.getMemoAppealDetails().getFacts());
            appealAffidavit.setVerification(applicationDto.getMemoAppealDetails().getAffidavitVerification());
            appealAffidavit.setPublished(true);
            appealAffidavit.setCreatedBy(fullname);
            appealAffidavit.setNoticeReference(applicationDto.getNoticeReference());
            appealAffidavitRepository.save(appealAffidavit);
            // send to kafka
            caseFiledProducer.sendFiledMemorandumDetails(applicationDto);

            return memorandumAppealRepository.save(memorandumAppealToSave);
        } catch (Exception e) {
            throw new JotException("Error filing memorandum: " + e.getMessage());
        }
    }


    private CaseDetailsDto mapEntityToDto(EcmsCases entity) {

        CaseDetailsDto dto = new CaseDetailsDto();

        dto.setCaseReference(entity.getCaseReference());
        dto.setFilingDate(entity.getFilingDate());
        dto.setCaseNo(entity.getCaseNo());
        dto.setCaseCode(entity.getCaseCode());
        dto.setCourt(entity.getCourt());
        dto.setCourtLevel(entity.getCourtLevel());
        dto.setCaseType(entity.getCaseType());
        dto.setCaseSubtype(entity.getCaseSubtype());

        List<PartiesResponseDto> complainants = new ArrayList<>();
        List<PartiesResponseDto> respondents = new ArrayList<>();

        for (EcmsCaseParty party : entity.getParties()) {

            PartiesResponseDto p = new PartiesResponseDto();
            p.setUuid(party.getUuid());
            p.setName(party.getName());

            if (party.getRole() == PartyRole.complainant) {
                complainants.add(p);
            } else if (party.getRole() == PartyRole.respondent) {
                respondents.add(p);
            }
        }

        dto.setComplainants(complainants);
        dto.setRespondents(respondents);

        return dto;
    }

    private String mapEntityToDtoString(EcmsCases entity) {

        try {
            CaseDetailsDto dto = new CaseDetailsDto();

            dto.setCaseReference(entity.getCaseReference());
            dto.setFilingDate(entity.getFilingDate());
            dto.setCaseNo(entity.getCaseNo());
            dto.setCaseCode(entity.getCaseCode());
            dto.setCourt(entity.getCourt());
            dto.setCourtLevel(entity.getCourtLevel());
            dto.setCaseType(entity.getCaseType());
            dto.setCaseSubtype(entity.getCaseSubtype());

            List<PartiesResponseDto> complainants = new ArrayList<>();
            List<PartiesResponseDto> respondents = new ArrayList<>();

            for (EcmsCaseParty party : entity.getParties()) {

                PartiesResponseDto p = new PartiesResponseDto();
                p.setUuid(party.getUuid());
                p.setName(party.getName());

                if (party.getRole() == PartyRole.complainant) {
                    complainants.add(p);
                } else if (party.getRole() == PartyRole.respondent) {
                    respondents.add(p);
                }
            }

            dto.setComplainants(complainants);
            dto.setRespondents(respondents);

            return objectMapper.writeValueAsString(dto);

        } catch (JsonProcessingException e) {
            throw new JotException(
                    "Failed to convert case details to JSON"
            );
        }
    }

    private CoaCaseDetailsDto mapEntityToDtoCoaString(AppealNotice entity) {

        CoaCaseDetailsDto dto = new CoaCaseDetailsDto();

        dto.setAppealReference(entity.getAppealReference());
        dto.setFilingDate(String.valueOf(entity.getSubmissionDate()));
        dto.setNoticeNo(entity.getNoticeNo());
        dto.setRegisteredCode(entity.getNoticeCode());
        dto.setCourt("CoA");
        dto.setCourtLevel("CoA");
        dto.setCaseType(String.valueOf(entity.getCaseSubtypeId()));
        dto.setCaseSubtype(String.valueOf(entity.getCaseSubtypeId()));

        List<PartiesResponseDto> complainants =
                complainantRepository
                        .findByAppealNoticeId(entity.getId())
                        .stream()
                        .map(this::mapComplainant)
                        .toList();

        List<PartiesResponseDto> respondents =
                respondentRepository
                        .findByAppealNoticeId(entity.getId())
                        .stream()
                        .map(this::mapRespondent)
                        .toList();

        dto.setComplainants(complainants);
        dto.setRespondents(respondents);

        return dto;

    }

    private PartiesResponseDto mapComplainant(Complainant entity) {

        PartiesResponseDto dto = new PartiesResponseDto();

        dto.setUuid(entity.getUuid());
        dto.setName(entity.getName());

        return dto;
    }

    private PartiesResponseDto mapRespondent(Respondent entity) {

        PartiesResponseDto dto = new PartiesResponseDto();

        dto.setUuid(entity.getUuid());
        dto.setName(entity.getName());

        return dto;
    }

    private EcmsCases mapDtoToEntity(CaseDetailsDto dto) {

        EcmsCases ecmsCase = new EcmsCases();

        ecmsCase.setCaseReference(dto.getCaseReference());
        ecmsCase.setFilingDate(dto.getFilingDate());
        ecmsCase.setCaseNo(dto.getCaseNo());
        ecmsCase.setCaseCode(dto.getCaseCode());
        ecmsCase.setCourt(dto.getCourt());
        ecmsCase.setCourtLevel(dto.getCourtLevel());
        ecmsCase.setCaseType(dto.getCaseType());
        ecmsCase.setCaseSubtype(dto.getCaseSubtype());
        ecmsCase.setCreatedBy("System");
        List<EcmsCaseParty> parties = new ArrayList<>();

        for (PartiesResponseDto p : dto.getComplainants()) {
            EcmsCaseParty party = new EcmsCaseParty();
            party.setExternalId(p.getId());
            party.setName(p.getName());
            party.setRole(PartyRole.complainant);
            party.setEcmsCase(ecmsCase);
            party.setCreatedBy("System");
            parties.add(party);
        }

        for (PartiesResponseDto p : dto.getRespondents()) {
            EcmsCaseParty party = new EcmsCaseParty();
            party.setExternalId(p.getId());
            party.setName(p.getName());
            party.setRole(PartyRole.respondent);
            party.setEcmsCase(ecmsCase);
            party.setCreatedBy("System");
            parties.add(party);
        }

        ecmsCase.setParties(parties);

        return ecmsCase;
    }

    @Transactional
    public void addOrUpdateBillCost(List<BillCostDto> dtos, Admission admission) {

        if (admission.getUuid() == null) {
            throw new JotException("Admission UUID cannot be null");
        }
        Admission persistedAdmission = admissionRepository.findById(admission.getUuid()).orElseThrow(() -> new JotException("Admission not found for UUID: " + admission.getId()));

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


    private String saveSubsequentFileToDisks(byte[] data, DocumentType documentType, ReplySubmission replySubmission) {
        Tika tika = new Tika();
        String extension = fileExtenstionsMap.getOrDefault(tika.detect(data), "pdf");

        String savedFileName = Utils.generateSubUniqueFileNames(extension, replySubmission);

        String directoryPath = getFolder(documentType);
        log.info("Directory Path: {}", directoryPath);
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            boolean created = directory.mkdirs(); // create all parent directories
            if (!created) {
                throw new RuntimeException("Failed to create directory: " + directoryPath);
            }
        }

        String filePath = directoryPath + "/" + savedFileName;

        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            log.info("Saving file to path: {}", filePath);
            fos.write(data);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        log.info("File saved successfully: {}", savedFileName);
        return savedFileName;
    }


    private String getFolder(DocumentType documentType) {
        log.info("Getting folder for document type: {}", documentType.name());
        var p = documentTypeFolderConfig.getPaths();
        if (p == null) {
            throw new JotException("Destination folder for " + documentType.name() + " is not properly configured");
        } else {
            String path = p.getOrDefault(documentType.name(), p.get("DEFAULT"));
            log.info("Resolved folder path: {}", path);
            return Objects.requireNonNull(path, "Destination folder for " + documentType.name() + " is not properly configured");

        }
    }

    private CaseDetailsDto fetchCaseDetailsByReference(String caseReference) {

        log.info("Fetching case details for reference: {}", caseReference);

        CaseDetailsBody body = userProfileService.extractEsbBody(
                efilingFeignClient.getCaseDetailsByReference(caseReference),
                "Failed to get case details for reference " + caseReference
        );

        if (body == null || body.getCaseDetails() == null) {
            throw new RuntimeException("No case details returned for reference " + caseReference);
        }

        log.info("Case details response body: {}", body);

        CaseDetailsDto details = body.getCaseDetails();

        log.info("Received case details: {}", details);

        return details;
    }

    private ProbateDetailsDto fetchProbateEstateByReference(String caseReference) {

        log.info("Fetching probate case details for reference: {}", caseReference);

        ProbateDetailsDto body = userProfileService.extractEsbBody(
                efilingFeignClient.getProbateAdministratorByReference(caseReference),
                "Failed to get case details for reference " + caseReference
        );

        if (body == null) {
            throw new RuntimeException("No case details returned for reference " + caseReference);
        }

        log.info("Case details response body: {}", body);

        return body;
    }

    @Override
    public UserProfileDto userDetails(String nidaNumber) {

        log.info("Fetching user details for reference: {}", nidaNumber);


        UserDetailsBody body = userProfileService.extractEsbBody(
                efilingFeignClient.getUserProfileByNidaNumber(nidaNumber),
                "Failed to get user details for nidaNumber " + nidaNumber
        );

        if (body == null || body.getUserDetails() == null) {
            throw new JotException("No user details returned for nidaNUmber " + nidaNumber);
        }

        log.info("User details response body: {}", body);

        UserProfileDto details = body.getUserDetails();

        log.info("Received User details: {}", details);

        return details;
    }

    @Override
    public AppealNotice coaApplicationCase(@Valid CoaApplicationDto applicationDto) {
        try {

            CourtSubmission courtSubmission = courtSubmissionRepository.findByUuid(applicationDto.getCourtSubmissionUuid()).orElseThrow(() ->
                    new JotException("Court submission with ID " + applicationDto.getCourtSubmissionUuid() + " not found"));

            ApplicationType applicationType = applicationTypeRepository.findByUuid(applicationDto.getApplicationTypeUuid()).orElseThrow(() ->
                    new JotException("Application type with UUID " + applicationDto.getApplicationTypeUuid() + " not found"));

            CaseSubType caseSubType = caseSubTypeRepository.findByUuid(applicationDto.getCaseSubtypeUuid()).orElseThrow(() -> new JotException("Case subtype with ID " + applicationDto.getCaseSubtypeUuid() + " not found"));

            int reference = ThreadLocalRandom.current().nextInt(1000000, 5000000);
            AppealNotice appealNotice = new AppealNotice();
            appealNotice.setSubmissionDate(LocalDate.now());
            appealNotice.setNoticeReference(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + reference);
            appealNotice.setNoticeNo(String.valueOf(reference));
            appealNotice.setNoticeYear(String.valueOf(LocalDate.now().getYear()));
            appealNotice.setCaseRegisterId(1);
            appealNotice.setIsApplication(true);
//        appealNotice.setFeeExemption();
            appealNotice.setUrgency(applicationDto.getUrgency());
            appealNotice.setUrgentReason(applicationDto.getUrgency().equals("urgent") ? applicationDto.getUrgentReason() : null);
            appealNotice.setPublished(true);
            appealNotice.setCaseSubtypeId(caseSubType.getId());
            appealNotice.setApplicationTypeId(applicationDto.getApplicationTypeUuid());

            if (applicationType.getId() == 2) {
                appealNotice.setIsStay(true);
                appealNotice.setUrgency("urgent");
                appealNotice.setUrgentReason("Applications for Stay of Execution.");
            }

            appealNotice.setAppealReference(null);
            appealNotice.setCourtSubmissionId(courtSubmission.getId());
            appealNotice.setCourtId(50L);
            appealNotice.setCreatedBy("System");
            appealNotice.setProfileId(null);
            appealNotice.setNoticeCode("AD/" + "CL" + "/" + "ZN" + "/" +
                    reference + "/" + LocalDate.now().getYear());

            appealNoticeRepository.save(appealNotice);

            NoticeApplication noticeApplication = new NoticeApplication();
            noticeApplication.setAppealNoticeUuid(appealNotice.getUuid());
            noticeApplication.setEnablingLaw(applicationDto.getEnablingLaw());
            noticeApplication.setPrayers(applicationDto.getPrayers());
            noticeApplication.setCreatedBy("System");
            noticeApplicationRepository.save(noticeApplication);

            casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), null, appealNotice);
            casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), null, appealNotice);
            lagalPractitionerService.addOrUpdateCoaLegalRepresentatives(applicationDto.getLegalPractitioner(), appealNotice);

            boolean hasExistingComplainants =
                    applicationDto.getExistingComplainants() != null
                            && applicationDto.getExistingComplainants().getComplainantUuids().get(0).getUuid() != null
                            && !applicationDto.getExistingComplainants().getComplainantUuids().isEmpty();

            boolean hasExistingRespondents =
                    applicationDto.getExistingRespondents() != null
                            && applicationDto.getExistingRespondents().getRespondentUuids().get(0).getUuid() != null
                            && !applicationDto.getExistingRespondents().getRespondentUuids().isEmpty();


            if (hasExistingComplainants || hasExistingRespondents) {
                casePartiesService.saveCoaExistingParties(applicationDto, appealNotice);
            }

            return appealNotice;
        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }

    @Override
    public String fileSubsequentDocument(String esbBody) throws Exception {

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
            // Mapping Reply Submission Dto with esbBody to get details
            ReplySubmissionEsbDto dto =
                    jsonMapper.treeToValue(
                            esbBodyNode,
                            ReplySubmissionEsbDto.class
                    );

            if (dto.getCaseReference() == null) {
                return govEsbHelper.failureResponse(null, "Case Reference Number cannot be null", "json");
            }

            log.info("case reference number: " + dto.getCaseReference());
//            CaseDetailsDto details = fetchCaseDetailsByReference(dto.getCaseReference());
//            log.info("case details: " + details.getCaseReference());

            SubmissionTypes submissionType =
                    submissionTypeRepository.findByUuid(dto.getSubmissionTypeUuid())
                            .orElse(null);

            if (submissionType == null) {
                return govEsbHelper.failureResponse(null, "Invalid submission type", "json");
            }

            ReplySubmission reply = new ReplySubmission();
            reply.setUuid(UUID.randomUUID());
            reply.setReplyDate(LocalDate.now());
            reply.setCaseReference(dto.getCaseReference());
            reply.setReplyContent(dto.getReplyContent());
            reply.setSubmissionType(submissionType);
            reply.setHasCourtFee(false);
//            reply.setAdmissionId(civil.getAdmissionId());
            reply.setCaseRegisterId(1L);
//            reply.setCourtId(civil.getCourtId());
            reply.setLabel(Labels.NEW);
            reply.setStatus(true);
            reply.setActive(true);
            reply.setCreatedBy("SYSTEM");
//            reply.setCaseNumber(civil.getCaseNo());

            admissionService.generateActivationCode(reply);

            ReplySubmission savedReply = replySubmissionRepository.save(reply);

            if (Boolean.FALSE.equals(dto.getHasCourtFee()) && dto.getExemptionTypeUuid() != null) {

                CourtExemption exemption = courtExemptionRepository.findByUuid(dto.getExemptionTypeUuid()).orElse(null);

                if (exemption == null) {
                    return govEsbHelper.failureResponse(null, "Court exemption not found", "json");
                }

                CaseExemption caseExemption = new CaseExemption();
                caseExemption.setUuid(UUID.randomUUID());
                caseExemption.setReplySubmission(savedReply);
                caseExemption.setCourtExemption(exemption);
                caseExemption.setCreatedBy("SYSTEM");
                caseExemptionRepository.save(caseExemption);
            }

            FiledReplyDocumentsResponse kafkaPayload = new FiledReplyDocumentsResponse();
            kafkaPayload.setReferenceNumber(dto.getCaseReference());
            kafkaPayload.setExemptionTypeUuid(dto.getExemptionTypeUuid());
            kafkaPayload.setSubmissionTypeUuid(dto.getSubmissionTypeUuid());
            kafkaPayload.setReplyContent(dto.getReplyContent());
            kafkaPayload.setHasCourtFee(dto.getHasCourtFee());
            List<FileResponse> files = new ArrayList<>();

            for (ReplyDocumentDto doc : dto.getReplyDocuments()) {

                if (doc.getFileBase64() == null) continue;

                byte[] data = Base64.getDecoder().decode(doc.getFileBase64());

                String savedFile = saveSubsequentFileToDisks(data, DocumentType.REPLY_SUBMISSION, savedReply);

                Upload upload = new Upload();
                upload.setFileName(savedFile);
                upload.setFileType(DocumentType.REPLY_SUBMISSION);
                upload.setCreatedBy("SYSTEM");
                upload.setCreatedAt(LocalDateTime.now());
                uploadRepository.save(upload);

                ReplyDocument replyDoc = new ReplyDocument();
                replyDoc.setReply(savedReply);
                replyDoc.setName(doc.getName());
                replyDoc.setPath("reply_submission/" + savedFile);
                replyDoc.setFile(savedFile);
                replyDoc.setCreatedBy("SYSTEM");

                replyDocumentRepository.save(replyDoc);
                FileResponse fr = new FileResponse();
                fr.setFileName(doc.getName());
                fr.setReferenceNumber(null);
                fr.setFilePath("reply_submission/" + savedFile);
                fr.setFile(savedFile);
                files.add(fr);
            }

            kafkaPayload.setFiles(files);

            Remark remark = new Remark();
            remark.setUuid(UUID.randomUUID());
            remark.setReason("For Filing Subsequent Documents");
            remark.setLabel(Labels.NEW);
            remark.setDate(LocalDate.now());
            remark.setCreatedBy("SYSTEM");
            remarkRepository.save(remark);

            caseFiledProducer.sendSubsequentSocument(kafkaPayload);

            // create a response body to send to producer
            ObjectNode data = jsonMapper.createObjectNode();
            data.put("submissionType", submissionType.getName());
            data.put("caseReference", dto.getCaseReference());
            data.put("message", "Submission document filed successfully");
            ObjectNode body = jsonMapper.createObjectNode();
            body.set("data", data);
            String esbResponse = jsonMapper.writeValueAsString(body);
            return govEsbHelper.successResponse(esbResponse, "json");

        } catch (Exception e) {
            return govEsbHelper.failureResponse(null, "Error filing subsequent documents: " + e.getMessage(), "json");
        }
    }

//    @Override
//    public String getCaseDetails(String esbBody) throws Exception {
//        try {
//            VerifiedEsbRequestDto verifiedEsbRequestDto = esbRequestService.verify(esbBody);
//            log.info("Check a verified body first: {}", verifiedEsbRequestDto);
//            JsonNode esbBodyNode = verifiedEsbRequestDto.getEsbBody();
//            String requestId = verifiedEsbRequestDto.getRequestId();
//            String caseReference = esbBodyNode.get("caseReference").asText();
//
//            if (caseReference == null){
//                return govEsbHelper.failureResponse(null,"The case reference cannt be null","json");
//            }
//
//            Optional<EcmsCases> cachedCase = ecmsCaseRepository.findByCaseReference(caseReference);
//
//            if (cachedCase.isPresent()) {
//                return mapEntityToDtoString(cachedCase.get());
//            }
//
//            // create a response body to send to producer
//            JsonMapper jsonMapper = new JsonMapper();
//            String data = mapEntityToDtoString(savedCase);
//            JsonNode dataNode = jsonMapper.readTree(data);
//            ObjectNode body = jsonMapper.createObjectNode();
//            body.set("data", dataNode);
//            String esbResponse = jsonMapper.writeValueAsString(body);
//            return govEsbHelper.successResponse(esbResponse, "json");
//        } catch (Exception e) {
//            return govEsbHelper.failureResponse(null, "Error try to get case details: " + e.getMessage(), "json");
//        }
//    }

    @Override
    public String getCaseDetails(String esbBody) throws Exception {
        try {

            // 1. Verify ESB request
            VerifiedEsbRequestDto verifiedEsbRequestDto =
                    esbRequestService.verify(esbBody);

            log.info(
                    "Verified ESB request: {}",
                    verifiedEsbRequestDto
            );

            // 2. Get verified ESB body
            JsonNode esbBodyNode =
                    verifiedEsbRequestDto.getEsbBody();

            // 3. Get request ID
            String requestId =
                    verifiedEsbRequestDto.getRequestId();

            log.info(
                    "Processing case details request. requestId={}",
                    requestId
            );

            // 4. Validate ESB body
            if (esbBodyNode == null
                    || esbBodyNode.isNull()
                    || esbBodyNode.isEmpty()) {

                return govEsbHelper.failureResponse(
                        null,
                        "ESB body cannot be null or empty",
                        "json"
                );
            }

            // 5. Get caseReference safely
            JsonNode caseReferenceNode =
                    esbBodyNode.get("caseReference");

            if (caseReferenceNode == null
                    || caseReferenceNode.isNull()
                    || caseReferenceNode.asText().isBlank()) {

                return govEsbHelper.failureResponse(
                        null,
                        "The case reference cannot be null or empty",
                        "json"
                );
            }

            String caseReference =
                    caseReferenceNode.asText().trim();

            log.info(
                    "Searching case. requestId={}, caseReference={}",
                    requestId,
                    caseReference
            );

            // 6. Search case from local database
            Optional<EcmsCases> cachedCase =
                    ecmsCaseRepository
                            .findByCaseReference(caseReference);

            // 7. Case not found
            if (cachedCase.isEmpty()) {

                log.warn(
                        "Case not found. requestId={}, caseReference={}",
                        requestId,
                        caseReference
                );

                return govEsbHelper.failureResponse(
                        null,
                        "Case not found for case reference: "
                                + caseReference,
                        "json"
                );
            }

            // 8. Get existing case
            EcmsCases caseEntity =
                    cachedCase.get();

            log.info(
                    "Case found. requestId={}, caseReference={}, id={}",
                    requestId,
                    caseReference,
                    caseEntity.getId()
            );

            // 9. Map Entity -> DTO JSON
            String data =
                    mapEntityToDtoString(caseEntity);

            log.info(
                    "Mapped case data. requestId={}, caseReference={}",
                    requestId,
                    caseReference
            );

            // 10. Convert mapped JSON string to JsonNode
            ObjectMapper objectMapper =
                    new ObjectMapper();

            JsonNode dataNode =
                    objectMapper.readTree(data);

            // 11. Create response body
            ObjectNode body =
                    objectMapper.createObjectNode();

            body.set(
                    "data",
                    dataNode
            );

            // 12. Convert response body to JSON
            String esbResponse =
                    objectMapper.writeValueAsString(body);

            log.info(
                    "Returning case details. requestId={}, caseReference={}",
                    requestId,
                    caseReference
            );

            // 13. Return successful ESB response
            return govEsbHelper.successResponse(
                    esbResponse,
                    "json"
            );

        } catch (JotException e) {

            log.error(
                    "Jot error getting case details: {}",
                    e.getMessage(),
                    e
            );

            return govEsbHelper.failureResponse(
                    null,
                    e.getMessage(),
                    "json"
            );

        } catch (Exception e) {

            log.error(
                    "Unexpected error getting case details",
                    e
            );

            return govEsbHelper.failureResponse(
                    null,
                    "Error trying to get case details: "
                            + e.getMessage(),
                    "json"
            );
        }
    }

    @Override
    public String fileCoaMemorandumAppeal(String esbBody) throws Exception {
        try {
            VerifiedEsbRequestDto verifiedEsbRequestDto = esbRequestService.verify(esbBody);
            JsonNode esbBodyNode = verifiedEsbRequestDto.getEsbBody();
            String requestId = verifiedEsbRequestDto.getRequestId();

            JsonMapper jsonMapper = new JsonMapper();
            MemorandumAppealDto dto =
                    jsonMapper.treeToValue(
                            esbBodyNode,
                            MemorandumAppealDto.class
                    );

            AppealNotice appealNotice = appealNoticeRepository.findByNoticeReference(dto.getNoticeReference()).orElse(null);
            if (appealNotice == null) {
                return govEsbHelper.failureResponse(null, "Notice with this notice reference " + dto.getNoticeReference() + " not found", "json");
            }

            Optional<MemorandumAppeal> memorandumAppeal = memorandumAppealRepository.findByNoticeReference(dto.getNoticeReference());
            if (memorandumAppeal.isPresent()) {
                return govEsbHelper.failureResponse(null, "Memorandum with this notice reference " + dto.getNoticeReference() + " already exist", "json");
            }

            String fullname = null;
            Long profileId = null;

//            if (dto.getNin() != null && !dto.getNin().isBlank()) { // Get fullname for the personal filed memorandum
//
//                UserDetailsBody userDetailsBody = userProfileService.extractEsbBody(
//                        efilingFeignClient.getUserProfileByNidaNumber(dto.getNin()),
//                        "Failed to get user details for nidaNumber " + dto.getNin()
//                );
//
//                if (userDetailsBody != null && userDetailsBody.getUserDetails() != null) {
//
//                    UserProfileDto user = userDetailsBody.getUserDetails();
//
//                    fullname = user.getFirstname() + " " + user.getLastname();
//                    profileId = user.getProfileId();
//                }
//            }

            MemorandumAppeal memorandumAppealToSave = new MemorandumAppeal();
            memorandumAppealToSave.setNoticeReference(dto.getNoticeReference());
            memorandumAppealToSave.setGroundAppeal(dto.getMemoAppealDetails().getGroundsAppeal());
            memorandumAppealToSave.setPrayer(dto.getMemoAppealDetails().getPrayer());
            memorandumAppealToSave.setVerification(dto.getMemoAppealDetails().getGroundVerification());
            memorandumAppealToSave.setPublished(true);
            memorandumAppealToSave.setCreatedBy(fullname);
            memorandumAppealToSave.setCaseRegisterId(1);
            memorandumAppealToSave.setLabel(Labels.DRAFT);
            memorandumAppealToSave.setCourtId(appealNotice.getCourtId());
            memorandumAppealToSave.setFeeExemption(dto.getHasCourtFee());

            AppealAffidavit appealAffidavit = new AppealAffidavit();
            appealAffidavit.setEnablingLaw(dto.getMemoAppealDetails().getEnablingLaw());
            appealAffidavit.setFacts(dto.getMemoAppealDetails().getFacts());
            appealAffidavit.setVerification(dto.getMemoAppealDetails().getAffidavitVerification());
            appealAffidavit.setPublished(true);
            appealAffidavit.setCreatedBy(fullname);
            appealAffidavit.setNoticeReference(dto.getNoticeReference());
            appealAffidavitRepository.save(appealAffidavit);

            if (Boolean.FALSE.equals(dto.getHasCourtFee()) && dto.getCaseExemption().getExemptionTypeId() != null) { // Check exemption
                Optional<CourtExemption> courtExemption = courtExemptionRepository.findById(dto.getCaseExemption().getExemptionTypeId());
                if (courtExemption.isEmpty()) {
                    return govEsbHelper.failureResponse(null, "Invalid Court Exemption with ID: " + dto.getCaseExemption().getExemptionTypeId(), "json");
                }

                CaseExemption caseExemption = new CaseExemption();
                caseExemption.setUuid(UUID.randomUUID());
                caseExemption.setMemorandumAppeal(memorandumAppealToSave);
                caseExemption.setCourtExemption(courtExemption.get());
                caseExemption.setCreatedBy(fullname);
                caseExemptionRepository.save(caseExemption);

            }
            // send to kafka
//            caseFiledProducer.sendFiledMemorandumDetails(dto);
            memorandumAppealRepository.save(memorandumAppealToSave);
            // create a response body to send to producer
            ObjectNode data = jsonMapper.createObjectNode();
            data.put("message", "Memorandum filed successfully please upload document");
            ObjectNode body = jsonMapper.createObjectNode();
            body.set("data", data);
            String esbResponse = jsonMapper.writeValueAsString(body);
            return govEsbHelper.successResponse(esbResponse, "json");
        } catch (Exception e) {
            return govEsbHelper.failureResponse(null, e.getMessage(), "json");
        }
    }

    @Override
    public ReplySubmission coaCivilSubsequentDocument(CoaReplySubmissionDto dto) {
        try {

            SubmissionTypes submissionType = submissionTypeRepository.findByUuid(dto.getSubmissionTypeUuid()).orElseThrow(() -> new JotException("Invalid submission type"));
            ReplySubmission reply = new ReplySubmission();
            reply.setUuid(UUID.randomUUID());
            reply.setReplyDate(LocalDate.now());
            reply.setReplyContent(dto.getReplyContent());
            reply.setSubmissionType(submissionType);
            reply.setAppealReference(dto.getAppealReference());
            reply.setNoticeReference(dto.getNoticeReference());
//            reply.setAdmissionId(civil.getAdmissionId());
            reply.setCaseRegisterId(1L);
//            reply.setCourtId(civil.getCourtId());
            reply.setLabel(Labels.NEW);
            reply.setStatus(true);
            reply.setActive(true);
            reply.setCreatedBy("SYSTEM");
//            reply.setCaseNumber(civil.getCaseNo());

            admissionService.generateActivationCode(reply);

            ReplySubmission savedReply = replySubmissionRepository.save(reply);

            if (Boolean.FALSE.equals(dto.getHasCourtFee()) && dto.getExemptionTypeUuid() != null) {

                CourtExemption exemption = courtExemptionRepository.findByUuid(dto.getExemptionTypeUuid()).orElseThrow(() -> new JotException("Court exemption not found"));

                CaseExemption caseExemption = new CaseExemption();
                caseExemption.setUuid(UUID.randomUUID());
                caseExemption.setReplySubmission(savedReply);
                caseExemption.setCourtExemption(exemption);
                caseExemption.setCreatedBy("SYSTEM");
                caseExemptionRepository.save(caseExemption);
            }

            FiledReplyDocumentsResponse kafkaPayload = new FiledReplyDocumentsResponse();
            kafkaPayload.setReferenceNumber(dto.getAppealReference());
            kafkaPayload.setExemptionTypeUuid(dto.getExemptionTypeUuid());
            kafkaPayload.setSubmissionTypeUuid(dto.getSubmissionTypeUuid());
            kafkaPayload.setReplyContent(dto.getReplyContent());
            kafkaPayload.setHasCourtFee(dto.getHasCourtFee());
            List<FileResponse> files = new ArrayList<>();

            for (ReplyDocumentDto doc : dto.getReplyDocuments()) {

                if (doc.getFileBase64() == null) continue;

                byte[] data = Base64.getDecoder().decode(doc.getFileBase64());

                String savedFile = saveSubsequentFileToDisks(data, DocumentType.REPLY_SUBMISSION, savedReply);

                Upload upload = new Upload();
                upload.setFileName(savedFile);
                upload.setFileType(DocumentType.REPLY_SUBMISSION);
                upload.setCreatedBy("SYSTEM");
                upload.setCreatedAt(LocalDateTime.now());
                uploadRepository.save(upload);

                ReplyDocument replyDoc = new ReplyDocument();
                replyDoc.setReply(savedReply);
                replyDoc.setName(doc.getName());
                replyDoc.setPath("reply_submission/" + savedFile);
                replyDoc.setFile(savedFile);
                replyDoc.setCreatedBy("SYSTEM");

                replyDocumentRepository.save(replyDoc);
                FileResponse fr = new FileResponse();
                fr.setFileName(doc.getName());
                fr.setReferenceNumber(null);
                fr.setFilePath("reply_submission/" + savedFile);
                fr.setFile(savedFile);
                files.add(fr);
            }

            kafkaPayload.setFiles(files);

            Remark remark = new Remark();
            remark.setUuid(UUID.randomUUID());
            remark.setReason("For Filing Subsequent Documents");
            remark.setLabel(Labels.NEW);
            remark.setDate(LocalDate.now());
            remark.setCreatedBy("SYSTEM");
            remarkRepository.save(remark);
            caseFiledProducer.sendSubsequentSocument(kafkaPayload);
            return savedReply;

        } catch (Exception e) {
            throw new JotException("Error filing subsequent documents: " + e.getMessage());
        }
    }

    @Override
    public String coaCivilSubsequentDocuments(String esbBody) throws Exception {
        try {
            VerifiedEsbRequestDto verifiedEsbRequestDto = esbRequestService.verify(esbBody);
            JsonNode esbBodyNode = verifiedEsbRequestDto.getEsbBody();
            String requestId = verifiedEsbRequestDto.getRequestId();
            JsonMapper jsonMapper = new JsonMapper();

            CoaReplySubmissionDto dto =
                    jsonMapper.treeToValue(
                            esbBodyNode,
                            CoaReplySubmissionDto.class
                    );
            SubmissionTypes submissionType = submissionTypeRepository.findByUuid(dto.getSubmissionTypeUuid()).orElse(null);
            if (submissionType == null) {
                return govEsbHelper.failureResponse(null, "Invalid submission type", "json");
            }

            ReplySubmission reply = new ReplySubmission();
            reply.setUuid(UUID.randomUUID());
            reply.setReplyDate(LocalDate.now());
            reply.setReplyContent(dto.getReplyContent());
            reply.setSubmissionType(submissionType);
            reply.setAppealReference(dto.getAppealReference());
            reply.setNoticeReference(dto.getNoticeReference());
            reply.setCaseRegisterId(1L);
            reply.setLabel(Labels.NEW);
            reply.setStatus(true);
            reply.setActive(true);
            reply.setCreatedBy("SYSTEM");
            admissionService.generateActivationCode(reply);

            ReplySubmission savedReply = replySubmissionRepository.save(reply);

            if (Boolean.FALSE.equals(dto.getHasCourtFee()) && dto.getExemptionTypeUuid() != null) {

                CourtExemption exemption = courtExemptionRepository.findByUuid(dto.getExemptionTypeUuid()).orElse(null);
                if (exemption == null) {
                    return govEsbHelper.failureResponse(null, "Court exemption not found", "json");
                }

                CaseExemption caseExemption = new CaseExemption();
                caseExemption.setUuid(UUID.randomUUID());
                caseExemption.setReplySubmission(savedReply);
                caseExemption.setCourtExemption(exemption);
                caseExemption.setCreatedBy("SYSTEM");
                caseExemptionRepository.save(caseExemption);
            }

            FiledReplyDocumentsResponse kafkaPayload = new FiledReplyDocumentsResponse();
            kafkaPayload.setReferenceNumber(dto.getAppealReference());
            kafkaPayload.setExemptionTypeUuid(dto.getExemptionTypeUuid());
            kafkaPayload.setSubmissionTypeUuid(dto.getSubmissionTypeUuid());
            kafkaPayload.setReplyContent(dto.getReplyContent());
            kafkaPayload.setHasCourtFee(dto.getHasCourtFee());
            List<FileResponse> files = new ArrayList<>();

            for (ReplyDocumentDto doc : dto.getReplyDocuments()) {

                if (doc.getFileBase64() == null) continue;

                byte[] data = Base64.getDecoder().decode(doc.getFileBase64());

                String savedFile = saveSubsequentFileToDisks(data, DocumentType.REPLY_SUBMISSION, savedReply);

                Upload upload = new Upload();
                upload.setFileName(savedFile);
                upload.setFileType(DocumentType.REPLY_SUBMISSION);
                upload.setCreatedBy("SYSTEM");
                upload.setCreatedAt(LocalDateTime.now());
                uploadRepository.save(upload);

                ReplyDocument replyDoc = new ReplyDocument();
                replyDoc.setReply(savedReply);
                replyDoc.setName(doc.getName());
                replyDoc.setPath("reply_submission/" + savedFile);
                replyDoc.setFile(savedFile);
                replyDoc.setCreatedBy("SYSTEM");

                replyDocumentRepository.save(replyDoc);
                FileResponse fr = new FileResponse();
                fr.setFileName(doc.getName());
                fr.setReferenceNumber(null);
                fr.setFilePath("reply_submission/" + savedFile);
                fr.setFile(savedFile);
                files.add(fr);
            }

            kafkaPayload.setFiles(files);

            Remark remark = new Remark();
            remark.setUuid(UUID.randomUUID());
            remark.setReason("For Filing Subsequent Documents");
            remark.setLabel(Labels.NEW);
            remark.setDate(LocalDate.now());
            remark.setCreatedBy("SYSTEM");
            remarkRepository.save(remark);
            caseFiledProducer.sendSubsequentSocument(kafkaPayload);
            // create a response body to send to producer
            ObjectNode data = jsonMapper.createObjectNode();
            data.put("appealReference", dto.getAppealReference());
            data.put("noticeReference", dto.getNoticeReference());
            data.put("message", "Submission document filed successfully");
            ObjectNode body = jsonMapper.createObjectNode();
            body.set("data", data);
            String esbResponse = jsonMapper.writeValueAsString(body);
            return govEsbHelper.successResponse(esbResponse, "json");

        } catch (Exception e) {
            return govEsbHelper.failureResponse(null, "Error filing subsequent documents: " + e.getMessage(), "json");
        }
    }

    @Override
    public String getProbateCaseEstateByReference(String esbBody) throws Exception {
        try {
            VerifiedEsbRequestDto verifiedEsbRequestDto = esbRequestService.verify(esbBody);
            JsonNode esbBodyNode = verifiedEsbRequestDto.getEsbBody();
            String caseReference = esbBodyNode.get("caseReference").asText();

            if (caseReference == null) {
                return govEsbHelper.failureResponse(null, "Case Reference Number cannot be null", "json");
            }

            ProbateDetailsDto details = fetchProbateEstateByReference(caseReference);
            log.info("case details: " + details.getCaseReference());
            JsonMapper jsonMapper = new JsonMapper();
            ObjectNode body = jsonMapper.createObjectNode();
            body.set("data", jsonMapper.valueToTree(details));
            String esbResponse = jsonMapper.writeValueAsString(body);
            return govEsbHelper.successResponse(esbResponse, "json");
        } catch (Exception e) {
            return govEsbHelper.failureResponse(null, "Error on get probate administrator of estate: " + e.getMessage(), "json");
        }
    }

    @Override
    public String coaEsbApplicationCase(String esbBody) throws Exception {
        try {
            VerifiedEsbRequestDto verifiedEsbRequestDto = esbRequestService.verify(esbBody);
            JsonNode esbBodyNode = verifiedEsbRequestDto.getEsbBody();
            JsonMapper jsonMapper = new JsonMapper();
            CoaApplicationDto applicationDto =
                    jsonMapper.treeToValue(
                            esbBodyNode,
                            CoaApplicationDto.class
                    );

            CourtSubmission courtSubmission = courtSubmissionRepository.findByUuid(applicationDto.getCourtSubmissionUuid()).orElseThrow(() ->
                    new JotException("Court submission with ID " + applicationDto.getCourtSubmissionUuid() + " not found"));

            ApplicationType applicationType = applicationTypeRepository.findByUuid(applicationDto.getApplicationTypeUuid()).orElseThrow(() ->
                    new JotException("Application type with UUID " + applicationDto.getApplicationTypeUuid() + " not found"));

            CaseSubType caseSubType = caseSubTypeRepository.findByUuid(applicationDto.getCaseSubtypeUuid()).orElseThrow(() -> new JotException("Case subtype with ID " + applicationDto.getCaseSubtypeUuid() + " not found"));

            int reference = ThreadLocalRandom.current().nextInt(1000000, 5000000);
            AppealNotice appealNotice = new AppealNotice();
            appealNotice.setSubmissionDate(LocalDate.now());
            appealNotice.setNoticeReference(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + reference);
            appealNotice.setNoticeNo(String.valueOf(reference));
            appealNotice.setNoticeYear(String.valueOf(LocalDate.now().getYear()));
            appealNotice.setCaseRegisterId(1);
            appealNotice.setIsApplication(true);
//        appealNotice.setFeeExemption();
            appealNotice.setUrgency(applicationDto.getUrgency());
            appealNotice.setUrgentReason(applicationDto.getUrgency().equals("urgent") ? applicationDto.getUrgentReason() : null);
            appealNotice.setPublished(true);
            appealNotice.setCaseSubtypeId(caseSubType.getId());
            appealNotice.setApplicationTypeId(applicationDto.getApplicationTypeUuid());

            if (applicationType.getId() == 2) {
                appealNotice.setIsStay(true);
                appealNotice.setUrgency("urgent");
                appealNotice.setUrgentReason("Applications for Stay of Execution.");
            }

            appealNotice.setAppealReference(null);
            appealNotice.setCourtSubmissionId(courtSubmission.getId());
            appealNotice.setCourtId(50L);
            appealNotice.setCreatedBy("System");
            appealNotice.setProfileId(null);
            appealNotice.setNoticeCode("AD/" + "CL" + "/" + "ZN" + "/" +
                    reference + "/" + LocalDate.now().getYear());

            appealNoticeRepository.save(appealNotice);

            NoticeApplication noticeApplication = new NoticeApplication();
            noticeApplication.setAppealNoticeUuid(appealNotice.getUuid());
            noticeApplication.setEnablingLaw(applicationDto.getEnablingLaw());
            noticeApplication.setPrayers(applicationDto.getPrayers());
            noticeApplication.setCreatedBy("System");
            noticeApplicationRepository.save(noticeApplication);

            casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), null, appealNotice);
            casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), null, appealNotice);
            lagalPractitionerService.addOrUpdateCoaLegalRepresentatives(applicationDto.getLegalPractitioner(), appealNotice);

            boolean hasExistingComplainants =
                    applicationDto.getExistingComplainants() != null && applicationDto.getExistingComplainants().getComplainantUuids().get(0).getUuid() != null;

            boolean hasExistingRespondents =
                    applicationDto.getExistingRespondents() != null && applicationDto.getExistingRespondents().getRespondentUuids().get(0).getUuid() != null;


            if (hasExistingComplainants || hasExistingRespondents) {
                casePartiesService.saveCoaExistingParties(applicationDto, appealNotice);
            }

            // create a response body to send to producer
            ObjectNode data = jsonMapper.createObjectNode();
            data.put("caseCode", appealNotice.getUuid().toString());
            data.put("message", "Case filed successfully Please Upload Documents");
            ObjectNode body = jsonMapper.createObjectNode();
            body.set("data", data);
            String esbResponse = jsonMapper.writeValueAsString(body);
            return govEsbHelper.successResponse(esbResponse, "json");
        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }

    @Override
    public String getCoaCaseDetails(String esbBody) throws Exception {
        try {
            VerifiedEsbRequestDto verified = esbRequestService.verify(esbBody);
            JsonNode esbBodyNode = verified.getEsbBody();
            String requestId = verified.getRequestId();
            String appealReference = esbBodyNode.path("appealReference").asText(null);
            if (appealReference == null || appealReference.isBlank()) {
                return govEsbHelper.failureResponse(
                        null,
                        "appealReference is required",
                        "json"
                );
            }

            log.info(
                    "Getting appeal case. requestId={}, appealReference={}",
                    requestId,
                    appealReference
            );

            AppealNotice appealNotice =
                    appealNoticeRepository
                            .findByAppealReference(appealReference)
                            .orElseThrow(() ->
                                    new JotException(
                                            "Appeal case not found: "
                                                    + appealReference
                                    )
                            );

            CoaCaseDetailsDto dto =
                    mapEntityToDtoCoaString(appealNotice);

            ObjectNode body =
                    objectMapper.createObjectNode();

            body.set(
                    "data",
                    objectMapper.valueToTree(dto)
            );

            String esbResponse =
                    objectMapper.writeValueAsString(body);

            return govEsbHelper.successResponse(
                    esbResponse,
                    "json"
            );

        } catch (Exception e) {

            log.error(
                    "Error trying to get appeal case details",
                    e
            );

            return govEsbHelper.failureResponse(
                    null,
                    "Error trying to get case details: " + e.getMessage(),
                    "json"
            );
        }
    }


}
