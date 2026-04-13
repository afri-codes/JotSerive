package tz.com.jotStakeholder.jotStakeHolderService.cronJob;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.dto.CaseSubTypeResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.dto.CaseSubtypeDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.entities.CaseSubType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.repository.CaseSubTypeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.dto.CourtExemptionDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.dto.CourtExemptionResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.entities.CourtExemption;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.repository.CourtExemptionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.dto.CourtLevelDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.dto.CourtLevelResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.entities.CourtLevels;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.repository.CourtLevelRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.dto.CourtSubmissionDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.dto.CourtSubmissionResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.entities.CourtSubmission;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.repository.CourtSubmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.dto.NatureDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.dto.NatureResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.entities.Nature;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.repository.NatureRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.dto.SubmissionTypeDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.dto.SubmissionTypeResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.entities.SubmissionTypes;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.repository.SubmissionTypeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.dto.CourtDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.dto.CourtResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.entities.Court;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.repository.CourtRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
@Slf4j
public class MasterDataUpdater {

    @Value("${case.subtype.url}")
    private String caseSubtypeUrl;
    @Value("${court.exemption.url}")
    private String courtExemptionUrl;
    @Value("${court.level.url}")
    private String courtLevelsUrl;
    @Value("${courts.url}")
    private String courtsUrl;
    @Value("${court.submission.url}")
    private String courtSubmissionUrl;
    @Value("${case.nature.url}")
    private String courtNatureUrl;
    @Value("${case.submission.type.url}")
    private String submissionTypeUrl;

    private final SubmissionTypeRepository submissionTypeRepository;
    private final NatureRepository natureRepository;
    private final CourtSubmissionRepository courtSubmissionRepository;
    private final CourtRepository courtRepository;
    private final CourtLevelRepository courtLevelRepository;
    private final CourtExemptionRepository courtExemptionRepository;
    private final CaseSubTypeRepository caseSubTypeRepository;

    private final RestTemplate restTemplate;

    @Scheduled(cron = "0 27 11 * * ?")
    public void syncCaseSubType() {

        ResponseEntity<CaseSubTypeResponseDto> responseEntity = restTemplate.getForEntity(caseSubtypeUrl, CaseSubTypeResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<CaseSubtypeDto> caseSubtypeDtos = responseEntity.getBody().getCase_subtypes();

            LocalDateTime now = LocalDateTime.now();

            for (CaseSubtypeDto dto : caseSubtypeDtos) {
                CaseSubType caseSubType;

                Optional<CaseSubType> existingSubmissionType = caseSubTypeRepository.findById(dto.getId());

                if (existingSubmissionType.isPresent()) {

                    caseSubType = existingSubmissionType.get();
                    caseSubType.setName(dto.getName());
                    caseSubType.setCaseRegisterId(dto.getCaseRegisterId());
                    caseSubType.setCaseCategoryId(dto.getCaseCategoryId());
                    caseSubType.setCaseSubtypeRegisterId(dto.getCaseSubtypeRegisterId());
                    caseSubType.setCode(dto.getCode());
                    caseSubType.setCaseTypeId(dto.getCaseTypeId());
                    caseSubType.setUpdatedAt(now);
                } else {
                    caseSubType = new CaseSubType();
                    caseSubType.setUuid(UUID.randomUUID());
                    caseSubType.setId(dto.getId());
                    caseSubType.setName(dto.getName());
                    caseSubType.setCaseRegisterId(dto.getCaseRegisterId());
                    caseSubType.setCaseCategoryId(dto.getCaseCategoryId());
                    caseSubType.setCaseSubtypeRegisterId(dto.getCaseSubtypeRegisterId());
                    caseSubType.setCode(dto.getCode());
                    caseSubType.setCaseTypeId(dto.getCaseTypeId());
                    caseSubType.setCreatedAt(now);
                    caseSubType.setUpdatedAt(now);
                }
                caseSubTypeRepository.save(caseSubType);
            }
        } else {
            throw new RuntimeException("Failed to fetch case subtype from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }

    }

    @Scheduled(cron = "0 27 11 * * ?")
    public void syncCourtExemption() {

        ResponseEntity<CourtExemptionResponseDto> responseEntity = restTemplate.getForEntity(courtExemptionUrl, CourtExemptionResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<CourtExemptionDto> courtExemptions = responseEntity.getBody().getExemptions();

            LocalDateTime now = LocalDateTime.now();

            for (CourtExemptionDto dto : courtExemptions) {
                CourtExemption courtExemption;

                Optional<CourtExemption> existingCourtExemption = courtExemptionRepository.findById(dto.getId());

                if (existingCourtExemption.isPresent()) {

                    courtExemption = existingCourtExemption.get();
                    courtExemption.setName(dto.getName());
                    courtExemption.setCaseRegisterId(dto.getCaseRegisterId());
                    courtExemption.setUpdatedAt(now);
                } else {
                    courtExemption = new CourtExemption();
                    courtExemption.setUuid(UUID.randomUUID());
                    courtExemption.setId(dto.getId());
                    courtExemption.setName(dto.getName());
                    courtExemption.setCaseRegisterId(dto.getCaseRegisterId());
                    courtExemption.setCreatedAt(now);
                    courtExemption.setUpdatedAt(now);
                }
                courtExemptionRepository.save(courtExemption);
            }
        } else {
            throw new RuntimeException("Failed to fetch court exemption from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }

    }


    @Scheduled(cron = "0 27 11 * * ?")
    public void syncCourtLevels() {

        ResponseEntity<CourtLevelResponseDto> responseEntity = restTemplate.getForEntity(courtLevelsUrl, CourtLevelResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<CourtLevelDto> courtLevels = responseEntity.getBody().getCourt_levels();

            LocalDateTime now = LocalDateTime.now();

            for (CourtLevelDto dto : courtLevels) {
                CourtLevels courtLevel;

                Optional<CourtLevels> existingCourtLevel = courtLevelRepository.findByCourtLevelId(dto.getId());

                if (existingCourtLevel.isPresent()) {

                    courtLevel = existingCourtLevel.get();
                    courtLevel.setName(dto.getName());
                    courtLevel.setCode(dto.getCode());
                    courtLevel.setUpdatedAt(now);
                    log.info("Updated existing CourtLevel with ID: {}", dto.getId());
                } else {
                    courtLevel = new CourtLevels();
                    courtLevel.setUuid(UUID.randomUUID());
                    courtLevel.setId(dto.getId());
                    courtLevel.setName(dto.getName());
                    courtLevel.setCode(dto.getCode());
                    courtLevel.setCreatedAt(now);
                    courtLevel.setUpdatedAt(now);
                    log.info("Created new CourtLevel with ID: {}", dto.getId());
                }
                courtLevelRepository.save(courtLevel);
            }
        } else {
            throw new RuntimeException("Failed to fetch court levels from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }

    }


    @Scheduled(cron = "0 27 11 * * ?")
    public void syncCourts() {


        ResponseEntity<CourtResponseDto> responseEntity = restTemplate.getForEntity(courtsUrl, CourtResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<CourtDto> courts = responseEntity.getBody().getCourts();
            log.info("Court Data Fetched: {}", courts);

            LocalDateTime now = LocalDateTime.now();

            for (CourtDto dto : courts) {
                Court court; // Declare the court variable

                Optional<Court> existingCourt = courtRepository.findById(dto.getId());

                if (existingCourt.isPresent()) {
                    // Update the existing court if found
                    court = existingCourt.get(); // Get the existing court
                    court.setName(dto.getName());
                    court.setCode(dto.getCode());
                    court.setCourtLevelId(dto.getCourtLevelId());
                    court.setDisplayName(dto.getDisplayName());
                    court.setDistrictId(dto.getDistrictId());
                    court.setSubSpCode(dto.getSubSpCode());
                    court.setWardId(dto.getWardId());
                    court.setZoneId(dto.getZoneId());
                    court.setActive(dto.getActive());
                    court.setUpdatedAt(now); // Update the timestamp
                } else {
                    // Create a new court if not found
                    court = new Court(); // Create a new instance
                    court.setUuid(UUID.randomUUID());
                    court.setId(dto.getId());
                    court.setName(dto.getName());
                    court.setCode(dto.getCode());
                    court.setCourtLevelId(dto.getCourtLevelId());
                    court.setDisplayName(dto.getDisplayName());
                    court.setDistrictId(dto.getDistrictId());
                    court.setSubSpCode(dto.getSubSpCode());
                    court.setWardId(dto.getWardId());
                    court.setZoneId(dto.getZoneId());
                    court.setActive(dto.getActive());
                    court.setCreatedAt(now); // Set creation timestamp
                    court.setUpdatedAt(now); // Set update timestamp
                    court.setDeletedAt(null); // Initialize deletedAt to null
                }
                courtRepository.save(court);
            }
        } else {
            // Throw a more detailed exception with status and reason
            throw new RuntimeException("Failed to fetch court from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }

    }


    @Scheduled(cron = "0 27 11 * * ?")
    public void syncCourtSubmission() {


        ResponseEntity<CourtSubmissionResponseDto> responseEntity = restTemplate.getForEntity(courtSubmissionUrl, CourtSubmissionResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<CourtSubmissionDto> courtSubmissions = responseEntity.getBody().getCourt_submissions();

            LocalDateTime now = LocalDateTime.now();

            for (CourtSubmissionDto dto : courtSubmissions) {
                CourtSubmission courtSubmission;

                Optional<CourtSubmission> existingSubmissionType = courtSubmissionRepository.findById(dto.getId());

                if (existingSubmissionType.isPresent()) {

                    courtSubmission = existingSubmissionType.get();
                    courtSubmission.setName(dto.getName());
                    courtSubmission.setCaseRegisterId(dto.getCaseRegisterId());
                    courtSubmission.setUpdatedAt(now);
                } else {
                    courtSubmission = new CourtSubmission();
                    courtSubmission.setUuid(UUID.randomUUID());
                    courtSubmission.setId(dto.getId());
                    courtSubmission.setName(dto.getName());
                    courtSubmission.setCaseRegisterId(dto.getCaseRegisterId());
                    courtSubmission.setCreatedAt(now);
                    courtSubmission.setUpdatedAt(now);
                }
                courtSubmissionRepository.save(courtSubmission);
            }
        } else {
            throw new RuntimeException("Failed to fetch court submission from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }

    }

    @Scheduled(cron = "0 18 16 * * ?", zone = "Africa/Dar_es_Salaam")
    public void syncCourtNature() {
        log.info("Starting sync of court nature data at {}", LocalDateTime.now());

        ResponseEntity<NatureResponseDto> responseEntity = restTemplate.getForEntity(courtNatureUrl, NatureResponseDto.class);
        log.info("Fetching court nature data from API: {}", courtNatureUrl);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<NatureDto> natureDtos = responseEntity.getBody().getCase_natures();
            log.info("Court Nature Data Fetched: {}", natureDtos);

            LocalDateTime now = LocalDateTime.now();

            for (NatureDto dto : natureDtos) {
                Nature nature;

                Optional<Nature> existingNature = natureRepository.findByNatureId(dto.getId());

                if (existingNature.isPresent()) {

                    nature = existingNature.get();
                    nature.setName(dto.getName());
                    nature.setCaseRegisterId(dto.getCaseRegisterId());
                    nature.setUpdatedAt(now);
                } else {
                    nature = new Nature();
                    nature.setUuid(UUID.randomUUID());
                    nature.setNatureId(dto.getId());
                    nature.setName(dto.getName());
                    nature.setCaseRegisterId(dto.getCaseRegisterId());
                    nature.setCreatedAt(now);
                    nature.setUpdatedAt(now);
                }
                natureRepository.save(nature);
                log.info("Saved Nature with ID: {}, Name: {}", nature.getId(), nature.getName());
            }
        } else {
            throw new RuntimeException("Failed to fetch court nature from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }

    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void syncCourtSubmissionType() {

        ResponseEntity<SubmissionTypeResponseDto> responseEntity = restTemplate.getForEntity(submissionTypeUrl, SubmissionTypeResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<SubmissionTypeDto> submissionTypes = responseEntity.getBody().getSubmission_types();

            LocalDateTime now = LocalDateTime.now();

            for (SubmissionTypeDto dto : submissionTypes) {
                SubmissionTypes submissionTypes1;

                Optional<SubmissionTypes> existingSubmissionType = submissionTypeRepository.findBySubmissionTypeId(dto.getId());

                if (existingSubmissionType.isPresent()) {

                    submissionTypes1 = existingSubmissionType.get();
                    submissionTypes1.setName(dto.getName());
                    submissionTypes1.setCaseRegisterId(dto.getCaseRegisterId());
                    submissionTypes1.setDescription(dto.getDescription());
                    submissionTypes1.setUpdatedAt(now);
                } else {
                    submissionTypes1 = new SubmissionTypes();
                    submissionTypes1.setUuid(UUID.randomUUID());
                    submissionTypes1.setSubmissionTypeId(dto.getId());
                    submissionTypes1.setName(dto.getName());
                    submissionTypes1.setCaseRegisterId(dto.getCaseRegisterId());
                    submissionTypes1.setDescription(dto.getDescription());
                    submissionTypes1.setCreatedAt(now);
                    submissionTypes1.setUpdatedAt(now);
                }
                submissionTypeRepository.save(submissionTypes1);
            }
        } else {
            throw new RuntimeException("Failed to fetch court submission type from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }

    }


}
