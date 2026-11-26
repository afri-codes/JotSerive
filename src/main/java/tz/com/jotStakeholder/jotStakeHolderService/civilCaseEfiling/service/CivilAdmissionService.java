package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.AdmissionNature;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.CaseExemption;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Civil;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionNatureRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.CaseExemptionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.CivilRepository;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import tz.com.jotStakeholder.jotStakeHolderService.enums.AppealType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.entities.CaseSubType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.repository.CaseSubTypeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.entities.CourtExemption;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.repository.CourtExemptionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.entities.CourtSubmission;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.repository.CourtSubmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.repository.NatureRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.entities.Court;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.repository.CourtRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CivilAdmissionService {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Value("${pushcode.jot-gateway-test}")
    private String pushCodeTest;

    private final CourtSubmissionRepository courtSubmissionRepository;
    private final CourtRepository courtRepository;
    private final NatureRepository natureRepository;
    private final CourtExemptionRepository courtExemptionRepository;
    private final CaseSubTypeRepository caseSubTypeRepository;
    private final AdmissionRepository admissionRepository;
    private final CaseExemptionRepository caseExemptionRepository;
    private final AdmissionNatureRepository admissionNatureRepository;
    private final CivilRepository civilRepository;
    private final GovEsbHelper5 govEsbHelper;
    private final ObjectMapper objectMapper;


    @Transactional
    public Admission admissionPlaintServiceMethod(CivilPlaintDto applicationDto) {

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findByUuid(applicationDto.getAdmission().getCaseSubtypeUuid());
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findByUuid(applicationDto.getAdmission().getCourtSubmissionUuid());
        Optional<Court> court = courtRepository.findByUuid(applicationDto.getAdmission().getCourtUuid());


        if (court.isEmpty()) {
            throw new JotException(" Court with  UUID {} does not exist: " + applicationDto.getAdmission().getCourtUuid());
        }

        if (optionalCaseSubType.isEmpty()) {
            throw new JotException("Invalid Case Category Case Subtype UUID: " + applicationDto.getAdmission().getCaseSubtypeUuid());
        }

        if (courtSubmission.isEmpty()) {
            throw new JotException("Court Submission ID cannot be null");
        }

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && (applicationDto.getCaseExemption() == null ||
                applicationDto.getCaseExemption().getExemptionTypeUuid() == null)) {
            throw new JotException("Exemption Type cannot be found when Has Court Fee is False");
        }

        Admission admission = new Admission();
        admission.setUuid(UUID.randomUUID());
        admission.setAdmissionYear(String.valueOf(LocalDate.now().getYear()));
        admission.setSubmissionDate(LocalDate.now());
        admission.setHasCourtFee(applicationDto.getAdmission().getHasCourtFee());
        admission.setUrgency(applicationDto.getAdmission().getUrgency());
        admission.setUrgentReason(applicationDto.getAdmission().getUrgentReason());
        admission.setCurrency(applicationDto.getAdmission().getCurrency());
        admission.setValue(applicationDto.getAdmission().getValue());
        admission.setStatus(true);
        admission.setAdmissionNo(null);
        admission.setAdmissionCode(null);
        admission.setReference(null);
        admission.setCaseSubtypeId(optionalCaseSubType.get().getCaseSubtypeId());
        admission.setCourtSubmissionId(courtSubmission.get().getCourtSubmissionId());
        admission.setCourtId(court.get().getCourtId());
        admission.setLabel(Labels.DRAFT);
        admission.setCaseCategoryId(optionalCaseSubType.get().getCaseCategoryId());
        admission.setCreatedBy("SYSTEM");
        generateUniqueCode(admission);
        var savedAdmission = admissionRepository.save(admission);

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && applicationDto.getCaseExemption().getExemptionTypeUuid() != null) {
            Optional<CourtExemption> courtExemption = courtExemptionRepository.findByUuid(applicationDto.getCaseExemption().getExemptionTypeUuid());
            if(courtExemption.isEmpty()){
                throw new JotException("Invalid Court Exemption with UUID: " + applicationDto.getCaseExemption().getExemptionTypeUuid());
            }

            CaseExemption caseExemption = new CaseExemption();
            caseExemption.setUuid(UUID.randomUUID());
            caseExemption.setAdmission(savedAdmission);
            caseExemption.setCourtExemption(courtExemption.get());
            caseExemption.setCreatedBy("SYSTEM");
            caseExemptionRepository.save(caseExemption);

        }

        if (applicationDto.getAdmission().getNature() != null && !applicationDto.getAdmission().getNature().isEmpty()) {
            applicationDto.getAdmission().getNature().stream()
                    .filter(dto -> dto.getNatureUuid() != null)
                    .forEach(natureDto -> {
                        var nature = natureRepository.findByUuid(natureDto.getNatureUuid())
                                .orElseThrow(() -> new IllegalArgumentException("Invalid Nature UUID: " + natureDto.getNatureUuid()));

                        AdmissionNature admissionNature = new AdmissionNature();
                        admissionNature.setUuid(UUID.randomUUID());
                        admissionNature.setAdmission(savedAdmission);
                        admissionNature.setNature(nature);
                        admissionNature.setCreatedBy("SYSTEM");
                        admissionNatureRepository.save(admissionNature);
                    });
        }

        return savedAdmission;
    }

    @Transactional
    public Admission admissionApplicationServiceMethod(CivilApplicationDto applicationDto) {

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findByUuid(applicationDto.getAdmission().getCaseSubtypeUuid());
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findByUuid(applicationDto.getAdmission().getCourtSubmissionUuid());
        Optional<Court> court = courtRepository.findByUuid(applicationDto.getAdmission().getCourtUuid());

        if (court.isEmpty()) {
            throw new JotException(" Court with  UUID {} does not exist: " + applicationDto.getAdmission().getCourtUuid());
        }

        if (optionalCaseSubType.isEmpty()) {
            throw new JotException("Invalid Case Category Case Subtype UUID: " + applicationDto.getAdmission().getCaseSubtypeUuid());
        }

        if (courtSubmission.isEmpty()) {
            throw new JotException("Court Submission ID cannot be null");
        }

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && (applicationDto.getCaseExemption() == null ||
                applicationDto.getCaseExemption().getExemptionTypeUuid() == null)) {
            throw new JotException("Exemption Type cannot be found when Has Court Fee is False");
        }

        if (applicationDto.getCaseReference() != null) {

            Optional<Civil> details = civilRepository.findByReference(applicationDto.getCaseReference());

            if (details.isEmpty()) {
                throw new JotException("Case with reference number: " + applicationDto.getCaseReference() + " does not exist");
            }

            Civil civil = details.get();

            if (civil.getLabel() == null) {
                throw new JotException("Case with reference number: " + applicationDto.getCaseReference() + " has no case status");
            }

            String caseStatus = civil.getLabel().toString();

            if (caseStatus == null) {
                throw new JotException("Case status is not defined.");
            }

            if ( caseStatus.equalsIgnoreCase("DECIDED")) {
                throw new JotException("Case with reference number: " + applicationDto.getCaseReference() + " is already decided. An Application cannot be filed.");
            }

        }

        Admission admission = new Admission();
        admission.setUuid(UUID.randomUUID());
        admission.setAdmissionYear(String.valueOf(LocalDate.now().getYear()));
        admission.setSubmissionDate(LocalDate.now());
        admission.setHasCourtFee(applicationDto.getAdmission().getHasCourtFee());
        admission.setUrgency(applicationDto.getAdmission().getUrgency());
        admission.setUrgentReason(applicationDto.getAdmission().getUrgentReason());
        admission.setCurrency(applicationDto.getAdmission().getCurrency());
        admission.setValue(applicationDto.getAdmission().getValue());
        admission.setStatus(true);
        admission.setAdmissionNo(null);
        admission.setAdmissionCode(null);
        admission.setReference(null);
        admission.setCaseSubtypeId(optionalCaseSubType.get().getCaseSubtypeId());
        admission.setCourtSubmissionId(courtSubmission.get().getCourtSubmissionId());
        admission.setCourtId(court.get().getCourtId());
        admission.setLabel(Labels.DRAFT);
        admission.setCaseCategoryId(optionalCaseSubType.get().getCaseCategoryId());
        admission.setCreatedBy("SYSTEM");
        generateUniqueCode(admission);
        var savedAdmission = admissionRepository.save(admission);

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && applicationDto.getCaseExemption().getExemptionTypeUuid() != null) {
            Optional<CourtExemption> courtExemption = courtExemptionRepository.findByUuid(applicationDto.getCaseExemption().getExemptionTypeUuid());
            if(courtExemption.isEmpty()){
                throw new JotException("Invalid Court Exemption with UUID: " + applicationDto.getCaseExemption().getExemptionTypeUuid());
            }

            CaseExemption caseExemption = new CaseExemption();
            caseExemption.setUuid(UUID.randomUUID());
            caseExemption.setAdmission(savedAdmission);
            caseExemption.setCourtExemption(courtExemption.get());
            caseExemption.setCreatedBy("SYSTEM");
            caseExemptionRepository.save(caseExemption);

        }

        if (applicationDto.getAdmission().getNature() != null && !applicationDto.getAdmission().getNature().isEmpty()) {
            applicationDto.getAdmission().getNature().stream()
                    .filter(dto -> dto.getNatureUuid() != null)
                    .forEach(natureDto -> {
                        var nature = natureRepository.findByUuid(natureDto.getNatureUuid())
                                .orElseThrow(() -> new IllegalArgumentException("Invalid Nature UUID: " + natureDto.getNatureUuid()));

                        AdmissionNature admissionNature = new AdmissionNature();
                        admissionNature.setUuid(UUID.randomUUID());
                        admissionNature.setAdmission(savedAdmission);
                        admissionNature.setNature(nature);
                        admissionNature.setCreatedBy("SYSTEM");
                        admissionNatureRepository.save(admissionNature);
                    });
        }

        return savedAdmission;
    }

    @Transactional
    public Admission AppealsServiceMethod(AppealCaseDto appealCaseDto) {

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findByUuid(appealCaseDto.getAdmission().getCaseSubtypeUuid());
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findByUuid(appealCaseDto.getAdmission().getCourtSubmissionUuid());
        Optional<Court> court = courtRepository.findByUuid(appealCaseDto.getAdmission().getCourtUuid());


        if (court.isEmpty()) {
            throw new JotException(" Court with  ID {} does not exist: " + appealCaseDto.getAdmission().getCourtUuid());
        }

        if (optionalCaseSubType.isEmpty()) {
            throw new JotException("Invalid Case Category Case Subtype ID: " + appealCaseDto.getAdmission().getCaseSubtypeUuid());
        }

        if (courtSubmission.isEmpty()) {
            throw new JotException("Court Submission ID cannot be null");
        }

        if (Boolean.FALSE.equals(appealCaseDto.getAdmission().getHasCourtFee()) && (appealCaseDto.getCaseExemption() == null ||
                appealCaseDto.getCaseExemption().getExemptionTypeUuid() == null)) {
            throw new JotException("Exemption Type cannot be found when Has Court Fee is False");
        }


        if (appealCaseDto.getCaseReference() != null) {

            Optional<Civil> details = civilRepository.findByReference(appealCaseDto.getCaseReference());

            if (details.isEmpty()) {
                throw new JotException("Case with reference number: " + appealCaseDto.getCaseReference() + " does not exist");
            }

            Civil civil = details.get();

            if (civil.getLabel() == null) {
                throw new JotException("Case with reference number: " + appealCaseDto.getCaseReference() + " has no case status");
            }

            String appealType = appealCaseDto.getAppealType();
            String caseStatus = civil.getLabel().toString();

            if (appealType == null) {
                throw new JotException("Appeal type is required.");
            }

            if (caseStatus == null) {
                throw new JotException("Case status is not defined.");
            }

            if (appealType.equalsIgnoreCase(AppealType.APPEAL_AGAINST_INTERLOCUTORY_DECISION.name()) && caseStatus.equalsIgnoreCase("DECIDED")) {
                throw new JotException("Case with reference number: " + appealCaseDto.getCaseReference() + " is already decided. An interlocutory appeal cannot be filed.");
            }

            if (appealType.equalsIgnoreCase(AppealType.APPEAL_AGAINST_FINAL_DECISION.name()) && caseStatus.equalsIgnoreCase("PENDING")) {
                throw new JotException("Case with reference number: " + appealCaseDto.getCaseReference() + " is not decided yet, cannot file an appeal.");
            }
        }

        Admission admission = new Admission();
        admission.setUuid(UUID.randomUUID());
        admission.setAdmissionYear(String.valueOf(LocalDate.now().getYear()));
        admission.setSubmissionDate(LocalDate.now());
        admission.setHasCourtFee(appealCaseDto.getAdmission().getHasCourtFee());
        admission.setUrgency(appealCaseDto.getAdmission().getUrgency());
        admission.setUrgentReason(appealCaseDto.getAdmission().getUrgentReason());
        admission.setCurrency(appealCaseDto.getAdmission().getCurrency());
        admission.setValue(appealCaseDto.getAdmission().getValue());
        admission.setStatus(true);
        admission.setAdmissionNo(null);
        admission.setAdmissionCode(null);
        admission.setReference(null);
        admission.setCaseSubtypeId(optionalCaseSubType.get().getCaseSubtypeId());
        admission.setCourtSubmissionId(courtSubmission.get().getCourtSubmissionId());
        admission.setCourtId(court.get().getId());
        admission.setLabel(Labels.DRAFT);
        admission.setProfileId(null);
        admission.setCaseCategoryId(optionalCaseSubType.get().getCaseCategoryId());
        admission.setCreatedBy("SYSTEM");
        generateUniqueCode(admission);
        var savedAdmission = admissionRepository.save(admission);

        if (Boolean.FALSE.equals(appealCaseDto.getAdmission().getHasCourtFee()) && appealCaseDto.getCaseExemption().getExemptionTypeUuid() != null) {
            Optional<CourtExemption> courtExemption = courtExemptionRepository.findByUuid(appealCaseDto.getCaseExemption().getExemptionTypeUuid());
            if(courtExemption.isEmpty()){
                throw new JotException("Invalid Court Exemption with ID: " + appealCaseDto.getCaseExemption().getExemptionTypeUuid());
            }

            CaseExemption caseExemption = new CaseExemption();
            caseExemption.setUuid(UUID.randomUUID());
            caseExemption.setAdmission(savedAdmission);
            caseExemption.setCourtExemption(courtExemption.get());
            caseExemption.setCreatedBy("SYSTEM");
            caseExemptionRepository.save(caseExemption);

        }

        if (appealCaseDto.getAdmission().getNature() != null && !appealCaseDto.getAdmission().getNature().isEmpty()) {
            appealCaseDto.getAdmission().getNature().stream()
                    .filter(dto -> dto.getNatureUuid() != null)
                    .forEach(natureDto -> {
                        var nature = natureRepository.findByUuid(natureDto.getNatureUuid())
                                .orElseThrow(() -> new IllegalArgumentException("Invalid Nature UUID: " + natureDto.getNatureUuid()));

                        AdmissionNature admissionNature = new AdmissionNature();
                        admissionNature.setUuid(UUID.randomUUID());
                        admissionNature.setAdmission(savedAdmission);
                        admissionNature.setNature(nature);
                        admissionNature.setCreatedBy("SYSTEM");
                        admissionNatureRepository.save(admissionNature);
                    });
        }

        return savedAdmission;
    }


    @Transactional
    public Admission admissionBillOfCostServiceMethod(@Valid CaseBillOfCostDto billOfCostDto) {

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findByUuid(billOfCostDto.getAdmission().getCaseSubtypeUuid());
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findByUuid(billOfCostDto.getAdmission().getCourtSubmissionUuid());
        Optional<Court> court = courtRepository.findByUuid(billOfCostDto.getAdmission().getCourtUuid());


        if (court.isEmpty()) {
            throw new JotException(" Court with  UUID {} does not exist: " + billOfCostDto.getAdmission().getCourtUuid());
        }

        if (optionalCaseSubType.isEmpty()) {
            throw new JotException("Invalid Case Category Case Subtype UUID: " + billOfCostDto.getAdmission().getCaseSubtypeUuid());
        }

        if (courtSubmission.isEmpty()) {
            throw new JotException("Court Submission ID cannot be null");
        }

        if (Boolean.FALSE.equals(billOfCostDto.getAdmission().getHasCourtFee()) && (billOfCostDto.getCaseExemption() == null ||
                billOfCostDto.getCaseExemption().getExemptionTypeUuid() == null)) {
            throw new JotException("Exemption Type cannot be found when Has Court Fee is False");
        }

        Admission admission = new Admission();
        admission.setUuid(UUID.randomUUID());
        admission.setAdmissionYear(String.valueOf(LocalDate.now().getYear()));
        admission.setSubmissionDate(LocalDate.now());
        admission.setHasCourtFee(billOfCostDto.getAdmission().getHasCourtFee());
        admission.setUrgency(billOfCostDto.getAdmission().getUrgency());
        admission.setUrgentReason(billOfCostDto.getAdmission().getUrgentReason());
        admission.setCurrency(billOfCostDto.getAdmission().getCurrency());
        admission.setValue(billOfCostDto.getAdmission().getValue());
        admission.setStatus(true);
        admission.setAdmissionNo(null);
        admission.setAdmissionCode(null);
        admission.setReference(null);
        admission.setCaseSubtypeId(optionalCaseSubType.get().getCaseSubtypeId());
        admission.setCourtSubmissionId(courtSubmission.get().getCourtSubmissionId());
        admission.setCourtId(court.get().getCourtId());
        admission.setLabel(Labels.DRAFT);
        admission.setProfileId(null);
        admission.setCaseCategoryId(optionalCaseSubType.get().getCaseCategoryId());
        admission.setCreatedBy("SYSTEM");
        generateUniqueCode(admission);
        var savedAdmission = admissionRepository.save(admission);

        if (Boolean.FALSE.equals(billOfCostDto.getAdmission().getHasCourtFee()) && billOfCostDto.getCaseExemption().getExemptionTypeUuid() != null) {
            Optional<CourtExemption> courtExemption = courtExemptionRepository.findByUuid(billOfCostDto.getCaseExemption().getExemptionTypeUuid());
            if(courtExemption.isEmpty()){
                throw new JotException("Invalid Court Exemption with ID: " + billOfCostDto.getCaseExemption().getExemptionTypeUuid());
            }

            CaseExemption caseExemption = new CaseExemption();
            caseExemption.setUuid(UUID.randomUUID());
            caseExemption.setAdmission(savedAdmission);
            caseExemption.setCourtExemption(courtExemption.get());
            caseExemption.setCreatedBy("SYSTEM");
            caseExemptionRepository.save(caseExemption);

        }

        if (billOfCostDto.getAdmission().getNature() != null && !billOfCostDto.getAdmission().getNature().isEmpty()) {
            billOfCostDto.getAdmission().getNature().stream()
                    .filter(dto -> dto.getNatureUuid() != null)
                    .forEach(natureDto -> {
                        var nature = natureRepository.findByUuid(natureDto.getNatureUuid())
                                .orElseThrow(() -> new IllegalArgumentException("Invalid Nature UUID: " + natureDto.getNatureUuid()));

                        AdmissionNature admissionNature = new AdmissionNature();
                        admissionNature.setUuid(UUID.randomUUID());
                        admissionNature.setAdmission(savedAdmission);
                        admissionNature.setNature(nature);
                        admissionNature.setCreatedBy("SYSTEM");
                        admissionNatureRepository.save(admissionNature);
                    });
        }

        return savedAdmission;
    }



    @Transactional
    public Admission admissionExecutionServiceMethod(@Valid CivilExecutionDto billOfCostDto) {

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findByUuid(billOfCostDto.getAdmission().getCaseSubtypeUuid());
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findByUuid(billOfCostDto.getAdmission().getCourtSubmissionUuid());
        Optional<Court> court = courtRepository.findByUuid(billOfCostDto.getAdmission().getCourtUuid());


        if (court.isEmpty()) {
            throw new JotException(" Court with  UUID {} does not exist: " + billOfCostDto.getAdmission().getCourtUuid());
        }

        if (optionalCaseSubType.isEmpty()) {
            throw new JotException("Invalid Case Category Case Subtype UUID: " + billOfCostDto.getAdmission().getCaseSubtypeUuid());
        }

        if (courtSubmission.isEmpty()) {
            throw new JotException("Court Submission ID cannot be null");
        }

        if (Boolean.FALSE.equals(billOfCostDto.getAdmission().getHasCourtFee()) && (billOfCostDto.getCaseExemption() == null ||
                billOfCostDto.getCaseExemption().getExemptionTypeUuid() == null)) {
            throw new JotException("Exemption Type cannot be found when Has Court Fee is False");
        }

        Admission admission = new Admission();
        admission.setUuid(UUID.randomUUID());
        admission.setAdmissionYear(String.valueOf(LocalDate.now().getYear()));
        admission.setSubmissionDate(LocalDate.now());
        admission.setHasCourtFee(billOfCostDto.getAdmission().getHasCourtFee());
        admission.setUrgency(billOfCostDto.getAdmission().getUrgency());
        admission.setUrgentReason(billOfCostDto.getAdmission().getUrgentReason());
        admission.setCurrency(billOfCostDto.getAdmission().getCurrency());
        admission.setValue(billOfCostDto.getAdmission().getValue());
        admission.setStatus(true);
        admission.setAdmissionNo(null);
        admission.setAdmissionCode(null);
        admission.setReference(null);
        admission.setCaseSubtypeId(optionalCaseSubType.get().getCaseSubtypeId());
        admission.setCourtSubmissionId(courtSubmission.get().getCourtSubmissionId());
        admission.setCourtId(court.get().getCourtId());
        admission.setLabel(Labels.DRAFT);
        admission.setProfileId(null);
        admission.setCaseCategoryId(optionalCaseSubType.get().getCaseCategoryId());
        admission.setCreatedBy("SYSTEM");
        generateUniqueCode(admission);
        var savedAdmission = admissionRepository.save(admission);

        if (Boolean.FALSE.equals(billOfCostDto.getAdmission().getHasCourtFee()) && billOfCostDto.getCaseExemption().getExemptionTypeUuid() != null) {
            Optional<CourtExemption> courtExemption = courtExemptionRepository.findByUuid(billOfCostDto.getCaseExemption().getExemptionTypeUuid());
            if(courtExemption.isEmpty()){
                throw new JotException("Invalid Court Exemption with ID: " + billOfCostDto.getCaseExemption().getExemptionTypeUuid());
            }

            CaseExemption caseExemption = new CaseExemption();
            caseExemption.setUuid(UUID.randomUUID());
            caseExemption.setAdmission(savedAdmission);
            caseExemption.setCourtExemption(courtExemption.get());
            caseExemption.setCreatedBy("SYSTEM");
            caseExemptionRepository.save(caseExemption);

        }

        if (billOfCostDto.getAdmission().getNature() != null && !billOfCostDto.getAdmission().getNature().isEmpty()) {
            billOfCostDto.getAdmission().getNature().stream()
                    .filter(dto -> dto.getNatureUuid() != null)
                    .forEach(natureDto -> {
                        var nature = natureRepository.findByUuid(natureDto.getNatureUuid())
                                .orElseThrow(() -> new IllegalArgumentException("Invalid Nature UUID: " + natureDto.getNatureUuid()));

                        AdmissionNature admissionNature = new AdmissionNature();
                        admissionNature.setUuid(UUID.randomUUID());
                        admissionNature.setAdmission(savedAdmission);
                        admissionNature.setNature(nature);
                        admissionNature.setCreatedBy("SYSTEM");
                        admissionNatureRepository.save(admissionNature);
                    });
        }

        return savedAdmission;
    }

    @Transactional
    public void generateUniqueCode(Admission admission) {
        Long maxId = admissionRepository.findMaxId();
        long nextSequence = (maxId == null ? 1 : maxId + 1);
        String code = "STKH-" + nextSequence;
        admission.setReferenceNumber(code);
    }




}
