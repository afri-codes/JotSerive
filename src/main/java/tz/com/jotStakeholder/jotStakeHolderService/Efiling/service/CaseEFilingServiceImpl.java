package tz.com.jotStakeholder.jotStakeHolderService.Efiling.service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.*;
import tz.com.jotStakeholder.jotStakeHolderService.Events.AdmissionEventPublisher;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CaseAdmissionEventPublisher;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.CaseFiledProducer;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.entities.CourtExemption;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.repository.CourtExemptionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.entities.SubmissionTypes;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.repository.SubmissionTypeRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor

public class CaseEFilingServiceImpl implements CaseEFilingService {


    private final AdmissionService admissionService;
    private final RemarkRepository remarkRepository;
    private final CasePartiesService casePartiesService;
    private final LagalPractitionerService lagalPractitionerService;
    private final CaseAdmissionEventPublisher eventPublisher;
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


    @Override
    @Transactional
    public Admission applicationCase(ApplicationDto applicationDto) {

        try {
            Admission admission;

            if(applicationDto.getAdmission() == null) {
                log.info("Starting application case processing for Admission");
                return null;
            }else {

                if(applicationDto.getAdmission() == null) {
                    throw new JotException("Admission details must be provided.");
                }

                if(applicationDto.getComplainant().isEmpty() && applicationDto.getRespondent().isEmpty()) {
                    throw new JotException("At least one complainant or respondent must be provided.");
                }

                if(applicationDto.getLegalPractitioner().isEmpty()) {
                    throw new JotException("At least one legal practitioner must be provided.");
                }

//                Optional<Civil> civilOptional = civilRepository.findByReferenceAndLabel(applicationDto.getApplicationReference(), Labels.PENDING);
//
//                if(civilOptional.isEmpty()){
//                    throw new JotException("Civil Case with Reference {} does not exist: " + applicationDto.getApplicationReference());
//                }


                admission = admissionService.admissionServiceMethod(applicationDto);
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission);
                lagalPractitionerService.addOrUpdateLegalRepresentatives(applicationDto.getLegalPractitioner(), admission);

                ApplicationDetail applicationDetail = new ApplicationDetail();
                applicationDetail.setUuid(UUID.randomUUID());
                applicationDetail.setAdmission(admission);
//                applicationDetail.setCivilId(civilOptional.get().getId());
                applicationDetail.setCaseReference(applicationDto.getApplicationReference());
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

            caseFiledProducer.sendApplicationCase(applicationDto);

            return admission;

        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Admission finalDecisionAppeal(AppealFinalDecisionDto applicationDto) {
        try {
            Admission admission;

            if(applicationDto.getAdmission() == null) {
                log.info("Starting application case processing for Admission");
                return null;
            }else {

                if(applicationDto.getAdmission() == null) {
                    throw new JotException("Admission details must be provided.");
                }

                if(applicationDto.getComplainant().isEmpty() && applicationDto.getRespondent().isEmpty()) {
                    throw new JotException("At least one complainant or respondent must be provided.");
                }

                if(applicationDto.getLegalPractitioner().isEmpty()) {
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
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission);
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

            if(applicationDto.getAdmission() == null) {
                log.info("Starting application case processing for Admission");
                return null;
            }else {

                if(applicationDto.getAdmission() == null) {
                    throw new JotException("Admission details must be provided.");
                }

                if(applicationDto.getComplainant().isEmpty() && applicationDto.getRespondent().isEmpty()) {
                    throw new JotException("At least one complainant or respondent must be provided.");
                }

                if(applicationDto.getLegalPractitioner().isEmpty()) {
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
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission);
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
    public ReplySubmission subsequentDocument(ReplySubmissionDto subsequentDocumentsDto) {
        try {
            if (subsequentDocumentsDto.getCaseReference() == null) {
                throw new JotException("Case Reference Number cannot be null");
            }

            Optional<Civil> civilOptional = civilRepository.findByReferenceAndLabel(subsequentDocumentsDto.getCaseReference(), Labels.PENDING);

            if (civilOptional.isPresent()) {

                Optional<SubmissionTypes> optionalSubmissionType = submissionTypeRepository.findById(subsequentDocumentsDto.getSubmissionTypeId());
                ReplySubmission replySubmission = new ReplySubmission();
                replySubmission.setUuid(UUID.randomUUID());
                replySubmission.setReplyDate(LocalDate.now());
                replySubmission.setCaseReference(civilOptional.get().getReference());
                replySubmission.setReplyContent(subsequentDocumentsDto.getReplyContent());
                replySubmission.setSubmissionType(optionalSubmissionType.get());
                replySubmission.setHasCourtFee(subsequentDocumentsDto.getHasCourtFee());
                replySubmission.setAdmissionId(civilOptional.get().getAdmissionId());
                replySubmission.setCaseRegisterId(1L);
                replySubmission.setCourtId(civilOptional.get().getCourtId());
                replySubmission.setLabel(Labels.NEW);
                replySubmission.setStatus(Boolean.FALSE);
                replySubmission.setActive(Boolean.FALSE);
                replySubmission.setCaseNumber(civilOptional.get().getCaseNo());
                admissionService.generateActivationCode(replySubmission);
                var savedReplySubmission = replySubmissionRepository.save(replySubmission);

                if (Boolean.FALSE.equals(subsequentDocumentsDto.getHasCourtFee()) && subsequentDocumentsDto.getExemptionTypeId() != null) {
                    Optional<CourtExemption> courtExemption = courtExemptionRepository.findById(subsequentDocumentsDto.getExemptionTypeId());
                    if (courtExemption.isEmpty()) {
                        throw new JotException("Court Exemption with ID: " + subsequentDocumentsDto.getSubmissionTypeId());
                    }

                    CaseExemption caseExemption = new CaseExemption();
                    caseExemption.setUuid(UUID.randomUUID());
                    caseExemption.setReplySubmission(replySubmission);
                    caseExemption.setCourtExemption(courtExemption.get());
                    caseExemptionRepository.save(caseExemption);
                }

                Remark remark = new Remark();
                remark.setUuid(UUID.randomUUID());
                remark.setAdmission(civilOptional.get().getAdmission());
                remark.setReason("For Filing Subsequent Documents");
                remark.setLabel(Labels.NEW);
                remark.setDate(LocalDate.now());
                remarkRepository.save(remark);

                caseFiledProducer.sendSubsequentSocument(subsequentDocumentsDto);

                return savedReplySubmission;
            } else {
                throw new JotException("Civil case not found with reference: " + subsequentDocumentsDto.getCaseReference());
            }
        } catch (Exception e) {
            throw new JotException("Error filing subsequent documents: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Admission firstInstance(FistInstanceDto applicationDto) {
        try {
            Admission admission;

            if(applicationDto.getAdmission() == null) {
                log.info("Starting application case processing for Admission");
                return null;
            }else {

                if(applicationDto.getAdmission() == null) {
                    throw new JotException("Admission details must be provided.");
                }

                if(applicationDto.getComplainant().isEmpty() && applicationDto.getRespondent().isEmpty()) {
                    throw new JotException("At least one complainant or respondent must be provided.");
                }

                if(applicationDto.getLegalPractitioner().isEmpty()) {
                    throw new JotException("At least one legal practitioner must be provided.");
                }


                admission = admissionService.admissionFirstInstanceServiceMethod(applicationDto);
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission);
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

            if(applicationDto.getAdmission() == null) {
                log.info("Starting application case processing for Admission");
                return null;
            }else {

                if(applicationDto.getAdmission() == null) {
                    throw new JotException("Admission details must be provided.");
                }

                if(applicationDto.getComplainant().isEmpty() && applicationDto.getRespondent().isEmpty()) {
                    throw new JotException("At least one complainant or respondent must be provided.");
                }

                if(applicationDto.getLegalPractitioner().isEmpty()) {
                    throw new JotException("At least one legal practitioner must be provided.");
                }


                admission = admissionService.admissionTribunalServiceMethod(applicationDto);
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission);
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

            if(applicationDto.getAdmission() == null) {
                log.info("Starting application case processing for Admission");
                return null;
            }else {

                if(applicationDto.getAdmission() == null) {
                    throw new JotException("Admission details must be provided.");
                }

                if(applicationDto.getComplainant().isEmpty() && applicationDto.getRespondent().isEmpty()) {
                    throw new JotException("At least one complainant or respondent must be provided.");
                }

                if(applicationDto.getLegalPractitioner().isEmpty()) {
                    throw new JotException("At least one legal practitioner must be provided.");
                }


                admission = admissionService.admissionBillCostServiceMethod(applicationDto);
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission);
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

            if(applicationDto.getAdmission() == null) {
                log.info("Starting application case processing for Admission");
                return null;
            }else {

                if(applicationDto.getAdmission() == null) {
                    throw new JotException("Admission details must be provided.");
                }

                if(applicationDto.getComplainant().isEmpty() && applicationDto.getRespondent().isEmpty()) {
                    throw new JotException("At least one complainant or respondent must be provided.");
                }

                if(applicationDto.getLegalPractitioner().isEmpty()) {
                    throw new JotException("At least one legal practitioner must be provided.");
                }


                admission = admissionService.admissionPlainServiceMethod(applicationDto);
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission);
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



}
