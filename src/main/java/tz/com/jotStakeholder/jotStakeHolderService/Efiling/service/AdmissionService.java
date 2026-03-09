package tz.com.jotStakeholder.jotStakeHolderService.Efiling.service;


import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.*;
import tz.com.jotStakeholder.jotStakeHolderService.FeignClientService.EfilingFeignClient;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.EsbResponse;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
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
import java.time.Year;
import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class AdmissionService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final AdmissionRepository admissionRepository;
    private final CourtSubmissionRepository courtSubmissionRepository;
    private final CourtRepository courtRepository;
    private final NatureRepository natureRepository;
    private final CaseExemptionRepository caseExemptionRepository;
    private final CourtExemptionRepository courtExemptionRepository;
    private final CaseSubTypeRepository caseSubTypeRepository;
    private final AdmissionNatureRepository admissionNatureRepository;
    private final ApplicationDetailsRepository applicationDetailRepository;
    private final AppealDetailsRepository appealDetailRepository;
    private final CivilRepository civilRepository;
    private final ReplySubmissionRepository replySubmissionRepository;
    private final EfilingFeignClient efilingFeignClient;
    private final AdmissionService admissionService;

    @Transactional
    public Admission admissionServiceMethod(ApplicationDto applicationDto) {

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findById(applicationDto.getAdmission().getCaseSubtypeId());
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findById(applicationDto.getAdmission().getCourtSubmissionId());
        Optional<Court> court = courtRepository.findById(applicationDto.getAdmission().getCourtId());



        if (court.isEmpty()) {
            throw new JotException(" Court with  ID {} does not exist: " + applicationDto.getAdmission().getCourtId());
        }

        if (optionalCaseSubType.isEmpty()) {
            throw new JotException("Invalid Case Category Case Subtype ID: " + applicationDto.getAdmission().getCaseSubtypeId());
        }

        if (courtSubmission.isEmpty()) {
            throw new JotException("Court Submission ID cannot be null");
        }

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && (applicationDto.getCaseExemption() == null ||
                        applicationDto.getCaseExemption().getExemptionTypeId() == null)) {
            throw new JotException("Exemption Type cannot be found when Has Court Fee is False");
        }

        var profileId = getUserProfileId(applicationDto.getLegalPractitioner().get(0).getNidaNumber());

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
        admission.setCaseSubtypeId(optionalCaseSubType.get().getId());
        admission.setCourtSubmissionId(courtSubmission.get().getId());
        admission.setCourtId(court.get().getId());
        admission.setLabel(Labels.DRAFT);
        admission.setProfileId(profileId);
        admission.setCaseCategoryId(optionalCaseSubType.get().getCaseCategoryId());
        admission.setCreatedBy("SYSTEM");
        generateUniqueCode(admission);
        var savedAdmission = admissionRepository.save(admission);

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && applicationDto.getCaseExemption().getExemptionTypeId() != null) {
            Optional<CourtExemption> courtExemption = courtExemptionRepository.findById(applicationDto.getCaseExemption().getExemptionTypeId());
            if(courtExemption.isEmpty()){
                throw new JotException("Invalid Court Exemption with ID: " + applicationDto.getCaseExemption().getExemptionTypeId());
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
                    .filter(dto -> dto.getNatureId() != null)
                    .forEach(natureDto -> {
                        var nature = natureRepository.findById(natureDto.getNatureId())
                                .orElseThrow(() -> new IllegalArgumentException("Invalid Nature ID: " + natureDto.getNatureId()));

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
    public Admission admissionPlainServiceMethod(PlaintDto applicationDto) {

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findById(applicationDto.getAdmission().getCaseSubtypeId());
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findById(applicationDto.getAdmission().getCourtSubmissionId());
        Optional<Court> court = courtRepository.findById(applicationDto.getAdmission().getCourtId());


        if (court.isEmpty()) {
            throw new JotException(" Court with  ID {} does not exist: " + applicationDto.getAdmission().getCourtId());
        }

        if (optionalCaseSubType.isEmpty()) {
            throw new JotException("Invalid Case Category Case Subtype ID: " + applicationDto.getAdmission().getCaseSubtypeId());
        }

        if (courtSubmission.isEmpty()) {
            throw new JotException("Court Submission ID cannot be null");
        }

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && (applicationDto.getCaseExemption() == null ||
                applicationDto.getCaseExemption().getExemptionTypeId() == null)) {
            throw new JotException("Exemption Type cannot be found when Has Court Fee is False");
        }

        var profileId = getUserProfileId(applicationDto.getLegalPractitioner().get(0).getNidaNumber());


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
        admission.setCaseSubtypeId(optionalCaseSubType.get().getId());
        admission.setCourtSubmissionId(courtSubmission.get().getId());
        admission.setCourtId(court.get().getId());
        admission.setLabel(Labels.DRAFT);
        admission.setProfileId(profileId);
        admission.setCaseCategoryId(optionalCaseSubType.get().getCaseCategoryId());
        admission.setCreatedBy("SYSTEM");
        generateUniqueCode(admission);
        var savedAdmission = admissionRepository.save(admission);

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && applicationDto.getCaseExemption().getExemptionTypeId() != null) {
            Optional<CourtExemption> courtExemption = courtExemptionRepository.findById(applicationDto.getCaseExemption().getExemptionTypeId());
            if(courtExemption.isEmpty()){
                throw new JotException("Invalid Court Exemption with ID: " + applicationDto.getCaseExemption().getExemptionTypeId());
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
                    .filter(dto -> dto.getNatureId() != null)
                    .forEach(natureDto -> {
                        var nature = natureRepository.findById(natureDto.getNatureId())
                                .orElseThrow(() -> new IllegalArgumentException("Invalid Nature ID: " + natureDto.getNatureId()));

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
    public Admission admissionAppealsServiceMethod(AppealFinalDecisionDto applicationDto) {

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findById(applicationDto.getAdmission().getCaseSubtypeId());
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findById(applicationDto.getAdmission().getCourtSubmissionId());
        Optional<Court> court = courtRepository.findById(applicationDto.getAdmission().getCourtId());
//        Optional<Civil> civilOptional = civilRepository.findByReferenceAndLabel(applicationDto.getAppealReference(), Labels.DECIDED);
//
//        if(civilOptional.isEmpty()){
//            throw new JotException("Civil Case with Reference {} does not exist: " + applicationDto.getAppealReference());
//        }

//        if(Labels.DECIDED != civilOptional.get().getLabel()){
//            throw new JotException("Only decided cases can be appealed. Case Reference: " + applicationDto.getAppealReference());
//        }

        if (court.isEmpty()) {
            throw new JotException(" Court with  ID {} does not exist: " + applicationDto.getAdmission().getCourtId());
        }

        if (optionalCaseSubType.isEmpty()) {
            throw new JotException("Invalid Case Category Case Subtype ID: " + applicationDto.getAdmission().getCaseSubtypeId());
        }

        if (courtSubmission.isEmpty()) {
            throw new JotException("Court Submission ID cannot be null");
        }

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && (applicationDto.getCaseExemption() == null ||
                applicationDto.getCaseExemption().getExemptionTypeId() == null)) {
            throw new JotException("Exemption Type cannot be found when Has Court Fee is False");
        }

        var profileId = getUserProfileId(applicationDto.getLegalPractitioner().get(0).getNidaNumber());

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
        admission.setCaseSubtypeId(optionalCaseSubType.get().getId());
        admission.setCourtSubmissionId(courtSubmission.get().getId());
        admission.setCourtId(court.get().getId());
        admission.setLabel(Labels.DRAFT);
        admission.setProfileId(profileId);
        admission.setCaseCategoryId(optionalCaseSubType.get().getCaseCategoryId());
        admission.setCreatedBy("SYSTEM");
        generateUniqueCode(admission);
        var savedAdmission = admissionRepository.save(admission);

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && applicationDto.getCaseExemption().getExemptionTypeId() != null) {
            Optional<CourtExemption> courtExemption = courtExemptionRepository.findById(applicationDto.getCaseExemption().getExemptionTypeId());
            if(courtExemption.isEmpty()){
                throw new JotException("Invalid Court Exemption with ID: " + applicationDto.getCaseExemption().getExemptionTypeId());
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
                    .filter(dto -> dto.getNatureId() != null)
                    .forEach(natureDto -> {
                        var nature = natureRepository.findById(natureDto.getNatureId())
                                .orElseThrow(() -> new IllegalArgumentException("Invalid Nature ID: " + natureDto.getNatureId()));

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
    public Admission admissionFirstInstanceServiceMethod(FistInstanceDto applicationDto) {

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findById(applicationDto.getAdmission().getCaseSubtypeId());
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findById(applicationDto.getAdmission().getCourtSubmissionId());
        Optional<Court> court = courtRepository.findById(applicationDto.getAdmission().getCourtId());


        if (court.isEmpty()) {
            throw new JotException(" Court with  ID {} does not exist: " + applicationDto.getAdmission().getCourtId());
        }

        if (optionalCaseSubType.isEmpty()) {
            throw new JotException("Invalid Case Category Case Subtype ID: " + applicationDto.getAdmission().getCaseSubtypeId());
        }

        if (courtSubmission.isEmpty()) {
            throw new JotException("Court Submission ID cannot be null");
        }

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && (applicationDto.getCaseExemption() == null ||
                applicationDto.getCaseExemption().getExemptionTypeId() == null)) {
            throw new JotException("Exemption Type cannot be found when Has Court Fee is False");
        }
        var profileId = getUserProfileId(applicationDto.getLegalPractitioner().get(0).getNidaNumber());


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
        admission.setCaseSubtypeId(optionalCaseSubType.get().getId());
        admission.setCourtSubmissionId(courtSubmission.get().getId());
        admission.setCourtId(court.get().getId());
        admission.setLabel(Labels.DRAFT);
        admission.setProfileId(profileId);
        admission.setCaseCategoryId(optionalCaseSubType.get().getCaseCategoryId());
        admission.setCreatedBy("SYSTEM");
        generateUniqueCode(admission);
        var savedAdmission = admissionRepository.save(admission);

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && applicationDto.getCaseExemption().getExemptionTypeId() != null) {
            Optional<CourtExemption> courtExemption = courtExemptionRepository.findById(applicationDto.getCaseExemption().getExemptionTypeId());
            if(courtExemption.isEmpty()){
                throw new JotException("Invalid Court Exemption with ID: " + applicationDto.getCaseExemption().getExemptionTypeId());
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
                    .filter(dto -> dto.getNatureId() != null)
                    .forEach(natureDto -> {
                        var nature = natureRepository.findById(natureDto.getNatureId())
                                .orElseThrow(() -> new IllegalArgumentException("Invalid Nature ID: " + natureDto.getNatureId()));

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
    public Admission admissionBillCostServiceMethod(@Valid BillOfCostDto applicationDto) {

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findById(applicationDto.getAdmission().getCaseSubtypeId());
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findById(applicationDto.getAdmission().getCourtSubmissionId());
        Optional<Court> court = courtRepository.findById(applicationDto.getAdmission().getCourtId());


        if (court.isEmpty()) {
            throw new JotException(" Court with  ID {} does not exist: " + applicationDto.getAdmission().getCourtId());
        }

        if (optionalCaseSubType.isEmpty()) {
            throw new JotException("Invalid Case Category Case Subtype ID: " + applicationDto.getAdmission().getCaseSubtypeId());
        }

        if (courtSubmission.isEmpty()) {
            throw new JotException("Court Submission ID cannot be null");
        }

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && (applicationDto.getCaseExemption() == null ||
                applicationDto.getCaseExemption().getExemptionTypeId() == null)) {
            throw new JotException("Exemption Type cannot be found when Has Court Fee is False");
        }

        var profileId = getUserProfileId(applicationDto.getLegalPractitioner().get(0).getNidaNumber());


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
        admission.setCaseSubtypeId(optionalCaseSubType.get().getId());
        admission.setCourtSubmissionId(courtSubmission.get().getId());
        admission.setCourtId(court.get().getId());
        admission.setLabel(Labels.DRAFT);
        admission.setProfileId(profileId);
        admission.setCaseCategoryId(optionalCaseSubType.get().getCaseCategoryId());
        admission.setCreatedBy("SYSTEM");
        generateUniqueCode(admission);
        var savedAdmission = admissionRepository.save(admission);

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && applicationDto.getCaseExemption().getExemptionTypeId() != null) {
            Optional<CourtExemption> courtExemption = courtExemptionRepository.findById(applicationDto.getCaseExemption().getExemptionTypeId());
            if(courtExemption.isEmpty()){
                throw new JotException("Invalid Court Exemption with ID: " + applicationDto.getCaseExemption().getExemptionTypeId());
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
                    .filter(dto -> dto.getNatureId() != null)
                    .forEach(natureDto -> {
                        var nature = natureRepository.findById(natureDto.getNatureId())
                                .orElseThrow(() -> new IllegalArgumentException("Invalid Nature ID: " + natureDto.getNatureId()));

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
    public Admission admissionTribunalServiceMethod(AppealTribunalDto applicationDto) {

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findById(applicationDto.getAdmission().getCaseSubtypeId());
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findById(applicationDto.getAdmission().getCourtSubmissionId());
        Optional<Court> court = courtRepository.findById(applicationDto.getAdmission().getCourtId());


        if (court.isEmpty()) {
            throw new JotException(" Court with  ID {} does not exist: " + applicationDto.getAdmission().getCourtId());
        }

        if (optionalCaseSubType.isEmpty()) {
            throw new JotException("Invalid Case Category Case Subtype ID: " + applicationDto.getAdmission().getCaseSubtypeId());
        }

        if (courtSubmission.isEmpty()) {
            throw new JotException("Court Submission ID cannot be null");
        }

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && (applicationDto.getCaseExemption() == null ||
                applicationDto.getCaseExemption().getExemptionTypeId() == null)) {
            throw new JotException("Exemption Type cannot be found when Has Court Fee is False");
        }

         var profileId = getUserProfileId(applicationDto.getLegalPractitioner().get(0).getNidaNumber());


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
        admission.setCaseSubtypeId(optionalCaseSubType.get().getId());
        admission.setCourtSubmissionId(courtSubmission.get().getId());
        admission.setCourtId(court.get().getId());
        admission.setLabel(Labels.DRAFT);
        admission.setProfileId(profileId);
        admission.setCaseCategoryId(optionalCaseSubType.get().getCaseCategoryId());
        admission.setCreatedBy("SYSTEM");
        generateUniqueCode(admission);
        var savedAdmission = admissionRepository.save(admission);

        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && applicationDto.getCaseExemption().getExemptionTypeId() != null) {
            Optional<CourtExemption> courtExemption = courtExemptionRepository.findById(applicationDto.getCaseExemption().getExemptionTypeId());
            if(courtExemption.isEmpty()){
                throw new JotException("Invalid Court Exemption with ID: " + applicationDto.getCaseExemption().getExemptionTypeId());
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
                    .filter(dto -> dto.getNatureId() != null)
                    .forEach(natureDto -> {
                        var nature = natureRepository.findById(natureDto.getNatureId())
                                .orElseThrow(() -> new IllegalArgumentException("Invalid Nature ID: " + natureDto.getNatureId()));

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



    @Transactional
    public void generateActivationCode(ReplySubmission replySubmission) {

        String year = String.valueOf(Year.now().getValue());
        String caseNumber = replySubmission.getCaseNumber();

        long nextSequence = replySubmissionRepository.countForUpdate(caseNumber) + 1;


        String sequence = String.format("%05d", nextSequence);

        String code = year + "-" + caseNumber + "-" + sequence;
        replySubmission.setDocumentNumber(code);

    }

    <T> T extractEsbBody(EsbResponse<T> response, String errorContext) {

        if (response == null || response.getData() == null) {
            throw new JotException("No response received from ESB");
        }

        if (!response.getData().isSuccess()) {
            throw new JotException(errorContext + ": " + response.getData().getMessage());
        }

        return response.getData().getEsbBody();
    }


    private Long getUserProfileId(String nidaNumber) {

        if (nidaNumber == null || nidaNumber.isBlank()) {
            return null;
        }

        UserDetailsBody userDetailsBody = admissionService.extractEsbBody(
                efilingFeignClient.getUserProfileByNidaNumber(nidaNumber),
                "Failed to get user details for nidaNumber " + nidaNumber
        );

        if (userDetailsBody == null || userDetailsBody.getUserDetails() == null) {
            return null;
        }

        return userDetailsBody.getUserDetails().getProfileId();
    }


}
