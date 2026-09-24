package tz.com.jotStakeholder.jotStakeHolderService.Efiling.service;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.GovesPayload.CaseSubtypeData;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.GovesPayload.CaseSubtypeSyncPayload;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.dto.CaseSubtypeDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.entities.CaseSubType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.repository.CaseSubTypeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.entities.CourtExemption;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.repository.CourtExemptionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.entities.CourtSubmission;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.repository.CourtSubmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.entities.Nature;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.repository.NatureRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.entities.Court;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.repository.CourtRepository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdmissionService {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Value("${pushcode.jot-gateway-test}")
    private String pushCodeTest;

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
    private final UserProfileService userProfileService;
    private final GovEsbHelper5 govEsbHelper;
    private final ObjectMapper objectMapper;

    @Transactional
    public Admission admissionServiceMethod(ApplicationDto applicationDto) {

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCaseSubtypeId()));
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCourtSubmissionId()));
        Optional<Court> court = courtRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCourtId()));



        if (court.isEmpty()) {
            throw new JotException(" Court with  ID {} does not exist: " + applicationDto.getAdmission().getCourtId());
        }

        if (optionalCaseSubType.isEmpty()) {
            throw new JotException("Invalid Case Category Case Subtype ID: " + applicationDto.getAdmission().getCaseSubtypeId());
        }

        if (courtSubmission.isEmpty()) {
            throw new JotException("Court Submission ID cannot be null");
        }

//        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && (applicationDto.getCaseExemption() == null ||
//                        applicationDto.getCaseExemption().getExemptionTypeId() == null)) {
//            throw new JotException("Exemption Type cannot be found when Has Court Fee is False");
//        }



        var profileId = userProfileService.getUserProfileId(applicationDto.getLegalPractitioner().get(0).getNidaNumber());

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
        admission.setProfileId(profileId);
        admission.setCaseCategoryId(optionalCaseSubType.get().getCaseCategoryId());
        admission.setCreatedBy("SYSTEM");
        generateUniqueCode(admission);
        var savedAdmission = admissionRepository.save(admission);

//        if (Boolean.FALSE.equals(applicationDto.getAdmission().getHasCourtFee()) && applicationDto.getCaseExemption().getExemptionTypeId() != null) {
//            Optional<CourtExemption> courtExemption = courtExemptionRepository.findById(applicationDto.getCaseExemption().getExemptionTypeId());
//            if(courtExemption.isEmpty()){
//                throw new JotException("Invalid Court Exemption with ID: " + applicationDto.getCaseExemption().getExemptionTypeId());
//            }
//
//            CaseExemption caseExemption = new CaseExemption();
//            caseExemption.setUuid(UUID.randomUUID());
//            caseExemption.setAdmission(savedAdmission);
//            caseExemption.setCourtExemption(courtExemption.get());
//            caseExemption.setCreatedBy("SYSTEM");
//            caseExemptionRepository.save(caseExemption);
//
//        }


        if (applicationDto.getAdmission().getNature() != null && !applicationDto.getAdmission().getNature().isEmpty()) {

            List<AdmissionNature> admissionNatures = applicationDto.getAdmission().getNature().stream()
                    .filter(dto -> dto.getNatureId() != null)
                    .map(natureDto -> {
                        Nature nature = natureRepository.findByUuid(UUID.fromString(natureDto.getNatureId()))
                                .orElseThrow(() -> new IllegalArgumentException("Invalid Nature ID: " + natureDto.getNatureId()));

                        AdmissionNature admissionNature = new AdmissionNature();
                        admissionNature.setUuid(UUID.randomUUID());
                        admissionNature.setAdmission(savedAdmission);
                        admissionNature.setNature(nature);
                        admissionNature.setCreatedBy("SYSTEM");

                        return admissionNature;
                    })
                    .toList();

            admissionNatureRepository.saveAll(admissionNatures);
        }

        return savedAdmission;
    }

//    @Transactional
//    public Admission admissionEsbServiceMethod(JsonNode esbBody) {
//
//        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCaseSubtypeId()));
//        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCourtSubmissionId()));
//        Optional<Court> court = courtRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCourtId()));
//
//
//
//        if (court.isEmpty()) {
//            throw new JotException(" Court with  ID {} does not exist: " + applicationDto.getAdmission().getCourtId());
//        }
//
//        if (optionalCaseSubType.isEmpty()) {
//            throw new JotException("Invalid Case Category Case Subtype ID: " + applicationDto.getAdmission().getCaseSubtypeId());
//        }
//
//        if (courtSubmission.isEmpty()) {
//            throw new JotException("Court Submission ID cannot be null");
//        }
//
//        var profileId = userProfileService.getUserProfileId(applicationDto.getLegalPractitioner().get(0).getNidaNumber());
//
//        Admission admission = new Admission();
//        admission.setUuid(UUID.randomUUID());
//        admission.setAdmissionYear(String.valueOf(LocalDate.now().getYear()));
//        admission.setSubmissionDate(LocalDate.now());
//        admission.setHasCourtFee(applicationDto.getAdmission().getHasCourtFee());
//        admission.setUrgency(applicationDto.getAdmission().getUrgency());
//        admission.setUrgentReason(applicationDto.getAdmission().getUrgentReason());
//        admission.setCurrency(applicationDto.getAdmission().getCurrency());
//        admission.setValue(applicationDto.getAdmission().getValue());
//        admission.setStatus(true);
//        admission.setAdmissionNo(null);
//        admission.setAdmissionCode(null);
//        admission.setReference(null);
//        admission.setCaseSubtypeId(optionalCaseSubType.get().getCaseSubtypeId());
//        admission.setCourtSubmissionId(courtSubmission.get().getCourtSubmissionId());
//        admission.setCourtId(court.get().getCourtId());
//        admission.setLabel(Labels.DRAFT);
//        admission.setProfileId(profileId);
//        admission.setCaseCategoryId(optionalCaseSubType.get().getCaseCategoryId());
//        admission.setCreatedBy("SYSTEM");
//        generateUniqueCode(admission);
//        var savedAdmission = admissionRepository.save(admission);
//
//        if (applicationDto.getAdmission().getNature() != null && !applicationDto.getAdmission().getNature().isEmpty()) {
//
//            List<AdmissionNature> admissionNatures = applicationDto.getAdmission().getNature().stream()
//                    .filter(dto -> dto.getNatureId() != null)
//                    .map(natureDto -> {
//                        Nature nature = natureRepository.findByUuid(UUID.fromString(natureDto.getNatureId()))
//                                .orElseThrow(() -> new IllegalArgumentException("Invalid Nature ID: " + natureDto.getNatureId()));
//
//                        AdmissionNature admissionNature = new AdmissionNature();
//                        admissionNature.setUuid(UUID.randomUUID());
//                        admissionNature.setAdmission(savedAdmission);
//                        admissionNature.setNature(nature);
//                        admissionNature.setCreatedBy("SYSTEM");
//
//                        return admissionNature;
//                    })
//                    .toList();
//
//            admissionNatureRepository.saveAll(admissionNatures);
//        }
//
//        return savedAdmission;
//    }

    @Transactional
    public Admission admissionPlainServiceMethod(PlaintDto applicationDto) {

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCaseSubtypeId()));
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCourtSubmissionId()));
        Optional<Court> court = courtRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCourtId()));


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

        var profileId = userProfileService.getUserProfileId(applicationDto.getLegalPractitioner().get(0).getNidaNumber());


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
                        var nature = natureRepository.findByUuid(UUID.fromString(natureDto.getNatureId()))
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

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCaseSubtypeId()));
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCourtSubmissionId()));
        Optional<Court> court = courtRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCourtId()));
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

        var profileId = userProfileService.getUserProfileId(applicationDto.getLegalPractitioner().get(0).getNidaNumber());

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
                        var nature = natureRepository.findByUuid(UUID.fromString(natureDto.getNatureId()))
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

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCaseSubtypeId()));
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCourtSubmissionId()));
        Optional<Court> court = courtRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCourtId()));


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
        var profileId = userProfileService.getUserProfileId(applicationDto.getLegalPractitioner().get(0).getNidaNumber());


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
                        var nature = natureRepository.findByUuid(UUID.fromString(natureDto.getNatureId()))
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

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCaseSubtypeId()));
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCourtSubmissionId()));
        Optional<Court> court = courtRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCourtId()));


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

        var profileId = userProfileService.getUserProfileId(applicationDto.getLegalPractitioner().get(0).getNidaNumber());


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
                        var nature = natureRepository.findByUuid(UUID.fromString(natureDto.getNatureId()))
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

        Optional<CaseSubType> optionalCaseSubType = caseSubTypeRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCaseSubtypeId()));
        Optional<CourtSubmission> courtSubmission = courtSubmissionRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCourtSubmissionId()));
        Optional<Court> court = courtRepository.findByUuid(UUID.fromString(applicationDto.getAdmission().getCourtId()));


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

         var profileId = userProfileService.getUserProfileId(applicationDto.getLegalPractitioner().get(0).getNidaNumber());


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
                        var nature = natureRepository.findByUuid(UUID.fromString(natureDto.getNatureId()))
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

    public String pushAllCaseSubtypes() throws Exception {

        List<CaseSubType> caseSubTypes =
                caseSubTypeRepository.findAll();

        List<CaseSubtypeDto> data = caseSubTypes.stream()
                .map(caseSubType -> new CaseSubtypeDto(
                        caseSubType.getId(),
                        caseSubType.getName(),
                        caseSubType.getCode(),
                        caseSubType.getCaseRegisterId(),
                        caseSubType.getCaseSubtypeRegisterId(),
                        caseSubType.getCaseTypeId(),
                        caseSubType.getCaseCategoryId()
                ))
                .toList();

        CaseSubtypeSyncPayload payload =
                new CaseSubtypeSyncPayload(
                        UUID.randomUUID().toString(),
                        "CASE_SUBTYPES_SYNC",
                        OffsetDateTime.now(),
                        "ECMS",
                        "EXTERNAL_GATEWAY",
                        new CaseSubtypeData(
                                data.size(),
                                data
                        )
                );

        String jsonPayload = objectMapper.writeValueAsString(payload);

        log.info("Sending case subtypes payload: {}", jsonPayload);

        log.info("Push code {}", pushCodeTest);
        String response = govEsbHelper.pushData(
                pushCodeTest,
                jsonPayload,
                "json"
        );

        log.info("GovESB response: {}", response);
        return response;
    }

}
