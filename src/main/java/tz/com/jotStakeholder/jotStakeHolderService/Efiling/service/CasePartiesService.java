package tz.com.jotStakeholder.jotStakeHolderService.Efiling.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.*;
import tz.com.jotStakeholder.jotStakeHolderService.FeignClientService.EfilingFeignClient;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
@AllArgsConstructor
@Slf4j
public class CasePartiesService {

    private final AdmissionRepository admissionRepository;
    private final ComplainantRepository complainantRepository;
    private final RespondentRepository respondentRepository;
    private final EcmsPartyRepository ecmsCasePartyRepository;
    private final EfilingFeignClient efilingFeignClient;
    private final UserProfileService userProfileService;
    private final AppealNoticeRepository appealNoticeRepository;

    @Transactional
    public void addOrUpdateComplainants(List<ComplainantDto> dtos,Admission admission,AppealNotice appealNotice) {
        if (dtos == null || dtos.isEmpty()) {
            return;
        }

        Admission persistedAdmission = null;
        AppealNotice persistedAppealNotice = null;

        // Admission was passed
        if (admission != null) {

            if (admission.getUuid() == null) {
                throw new JotException("Admission UUID cannot be null");
            }

            persistedAdmission = admissionRepository
                    .findByUuid(admission.getUuid())
                    .orElseThrow(() ->
                            new JotException(
                                    "Admission not found: " + admission.getUuid()
                            )
                    );
        }

        // Appeal notice was passed
        if (appealNotice != null) {

            if (appealNotice.getUuid() == null) {
                throw new JotException("Appeal Notice UUID cannot be null");
            }

            persistedAppealNotice = appealNoticeRepository
                    .findByUuid(appealNotice.getUuid())
                    .orElseThrow(() ->
                            new JotException(
                                    "Appeal Notice not found: "
                                            + appealNotice.getUuid()
                            )
                    );
        }

        // At least one parent must be provided
        if (persistedAdmission == null && persistedAppealNotice == null) {
            throw new JotException(
                    "Either Admission or Appeal Notice must be provided"
            );
        }

        Long firstComplainantId = null;

        for (int i = 0; i < dtos.size(); i++) {

            ComplainantDto dto = dtos.get(i);

            Complainant complainant = new Complainant();

            complainant.setUuid(UUID.randomUUID());

            // Attach to Admission when provided
            if (persistedAdmission != null) {
                complainant.setAdmission(persistedAdmission);
            }

            // Attach to Appeal Notice when provided
            if (persistedAppealNotice != null) {
                complainant.setAppealNotice(persistedAppealNotice);
            }

            complainant.setName(dto.getInstitutionName());
            complainant.setMobile(dto.getMobile());
            complainant.setPostcode(dto.getPostcode());
            complainant.setEmail(dto.getEmail());
            complainant.setAppearedAs(String.valueOf(dto.getAppearedAs()));
            complainant.setAddress(dto.getAddress());
            complainant.setCreatedBy("SYSTEM");

            Complainant saved =
                    complainantRepository.save(complainant);

            if (i == 0) {
                firstComplainantId = saved.getId();
            }
        }

        // Update Admission only when Admission was supplied
        if (persistedAdmission != null && firstComplainantId != null) {

            persistedAdmission.setComplainantId(firstComplainantId);

            admissionRepository.save(persistedAdmission);
        }

        // If AppealNotice also has complainantId, update it here
        if (persistedAppealNotice != null && firstComplainantId != null) {

            persistedAppealNotice.setComplainantId(firstComplainantId);

            appealNoticeRepository.save(persistedAppealNotice);
        }
    }

    @Transactional
    public void addOrUpdateRespondents(List<RespondentDto> dtos,Admission admission,AppealNotice appealNotice) {

        if (dtos == null || dtos.isEmpty()) {
            return;
        }

        Admission persistedAdmission = null;
        AppealNotice persistedAppealNotice = null;

        // Admission was provided
        if (admission != null) {

            if (admission.getUuid() == null) {
                throw new JotException("Admission UUID cannot be null");
            }

            persistedAdmission = admissionRepository
                    .findByUuid(admission.getUuid())
                    .orElseThrow(() ->
                            new JotException(
                                    "Admission not found: " + admission.getUuid()
                            )
                    );
        }

        // Appeal Notice was provided
        if (appealNotice != null) {

            if (appealNotice.getUuid() == null) {
                throw new JotException("Appeal Notice UUID cannot be null");
            }

            persistedAppealNotice = appealNoticeRepository
                    .findByUuid(appealNotice.getUuid())
                    .orElseThrow(() ->
                            new JotException(
                                    "Appeal Notice not found: "
                                            + appealNotice.getUuid()
                            )
                    );
        }

        // At least one must be provided
        if (persistedAdmission == null && persistedAppealNotice == null) {
            throw new JotException(
                    "Either Admission or Appeal Notice must be provided"
            );
        }

        Long firstRespondentId = null;

        for (int i = 0; i < dtos.size(); i++) {

            RespondentDto dto = dtos.get(i);

            Respondent respondent = new Respondent();

            respondent.setUuid(UUID.randomUUID());

            respondent.setNin(dto.getNin());
            respondent.setName(dto.getName());
            respondent.setGender(
                    dto.getGender() != null
                            ? dto.getGender().toString()
                            : null
            );
            respondent.setAge(dto.getAge());
            respondent.setMobile(dto.getMobile());
            respondent.setPostcode(dto.getPostcode());
            respondent.setEmail(dto.getEmail());
            respondent.setAppearedAs(
                    dto.getAppearedAs() != null
                            ? dto.getAppearedAs().toString()
                            : null
            );
            respondent.setAddress(dto.getAddress());

            // Set Admission only when provided
            if (persistedAdmission != null) {
                respondent.setAdmission(persistedAdmission);
            }

            // Set Appeal Notice only when provided
            if (persistedAppealNotice != null) {
                respondent.setAppealNotice(persistedAppealNotice);
            }

            respondent.setCreatedBy("SYSTEM");

            Respondent saved =
                    respondentRepository.save(respondent);

            if (i == 0) {
                firstRespondentId = saved.getId();
            }
        }

        // Update Admission only when Admission was provided
        if (persistedAdmission != null && firstRespondentId != null) {

            persistedAdmission.setRespondentId(firstRespondentId);

            admissionRepository.save(persistedAdmission);
        }

        // Update Appeal Notice only when Appeal Notice was provided
        if (persistedAppealNotice != null && firstRespondentId != null) {

            persistedAppealNotice.setRespondentId(firstRespondentId);

            appealNoticeRepository.save(persistedAppealNotice);
        }
    }

    @Transactional
    public void saveExistingParties(ApplicationDto dto, Admission admission) {

        if (admission == null || admission.getUuid() == null) {
            throw new JotException("Admission must be saved before adding existing parties.");
        }

        Optional<Admission> persistedAdmission = admissionRepository.findByUuid(admission.getUuid());

        Long firstComplainantId = null;
        Long firstRespondentId = null;

        // Process existing complainants wrapper
        if (dto.getExistingComplainants() != null &&
                dto.getExistingComplainants().getComplainantUuids() != null) {

            PartyIds ids = processExistingEntries(
                    dto.getExistingComplainants().getComplainantUuids(),
                    persistedAdmission.get()
            );

            if (firstComplainantId == null) firstComplainantId = ids.firstComplainantId();
            if (firstRespondentId == null) firstRespondentId = ids.firstRespondentId();
        }

        // Process existing respondents wrapper
        if (dto.getExistingRespondents() != null &&
                dto.getExistingRespondents().getRespondentUuids() != null) {

            PartyIds ids = processExistingEntries(
                    dto.getExistingRespondents().getRespondentUuids(),
                    persistedAdmission.get()
            );

            if (firstComplainantId == null) firstComplainantId = ids.firstComplainantId();
            if (firstRespondentId == null) firstRespondentId = ids.firstRespondentId();
        }

        // Update admission with first IDs
        if (firstComplainantId != null) {
            persistedAdmission.get().setComplainantId(firstComplainantId);
        }

        if (firstRespondentId != null) {
            persistedAdmission.get().setRespondentId(firstRespondentId);
        }

        admissionRepository.save(persistedAdmission.get());
    }

    @Transactional
    public void saveCoaExistingParties(CoaApplicationDto dto, AppealNotice notice) {

        if (notice == null || notice.getUuid() == null) {
            throw new JotException("Appeal notice must be saved before adding existing parties.");
        }

        Optional<AppealNotice> persistedAdmission = appealNoticeRepository.findByUuid(notice.getUuid());

        Long firstComplainantId = null;
        Long firstRespondentId = null;

        // Process existing complainants wrapper
        if (dto.getExistingComplainants() != null &&
                dto.getExistingComplainants().getComplainantUuids() != null) {

            PartyIds ids = processCoaExistingEntries(
                    dto.getExistingComplainants().getComplainantUuids(),
                    persistedAdmission.get()
            );

            if (firstComplainantId == null) firstComplainantId = ids.firstComplainantId();
            if (firstRespondentId == null) firstRespondentId = ids.firstRespondentId();
        }

        // Process existing respondents wrapper
        if (dto.getExistingRespondents() != null &&
                dto.getExistingRespondents().getRespondentUuids() != null) {

            PartyIds ids = processCoaExistingEntries(
                    dto.getExistingRespondents().getRespondentUuids(),
                    persistedAdmission.get()
            );

            if (firstComplainantId == null) firstComplainantId = ids.firstComplainantId();
            if (firstRespondentId == null) firstRespondentId = ids.firstRespondentId();
        }

        // Update admission with first IDs
        if (firstComplainantId != null) {
            persistedAdmission.get().setComplainantId(firstComplainantId);
        }

        if (firstRespondentId != null) {
            persistedAdmission.get().setRespondentId(firstRespondentId);
        }

        appealNoticeRepository.save(persistedAdmission.get());
    }

    @Transactional
    private PartyIds processExistingEntries(List<ArrayUuids> entries,
                                            Admission admission) {

        Long firstComplainantId = null;
        Long firstRespondentId = null;

        for (ArrayUuids entry : entries) {

            validateRoleFlags(entry);

            EcmsCaseParty ecmsParty = ecmsCasePartyRepository
                    .findByUuid(entry.getUuid())
                    .orElseThrow(() -> new JotException(
                            "ECMS party not found for UUID: " + entry.getUuid()));

            if (Boolean.TRUE.equals(entry.getIsComplainant())) {

                Complainant complainant = new Complainant();
                complainant.setUuid(UUID.randomUUID());
                complainant.setName(ecmsParty.getName());
                complainant.setAdmission(admission);
                complainant.setCreatedBy("SYSTEM");

                Complainant saved = complainantRepository.save(complainant);

                if (firstComplainantId == null) {
                    firstComplainantId = saved.getId();
                }

            } else {

                Respondent respondent = new Respondent();
                respondent.setUuid(UUID.randomUUID());
                respondent.setName(ecmsParty.getName());
                respondent.setAdmission(admission);
                respondent.setCreatedBy("SYSTEM");

                Respondent saved = respondentRepository.save(respondent);

                if (firstRespondentId == null) {
                    firstRespondentId = saved.getId();
                }
            }
        }

        return new PartyIds(firstComplainantId, firstRespondentId);
    }

    @Transactional
    private PartyIds processCoaExistingEntries(List<ArrayUuids> entries,
                                            AppealNotice notice) {

        Long firstComplainantId = null;
        Long firstRespondentId = null;

        for (ArrayUuids entry : entries) {

            validateRoleFlags(entry);

            EcmsCaseParty ecmsParty = ecmsCasePartyRepository
                    .findByUuid(entry.getUuid())
                    .orElseThrow(() -> new JotException(
                            "ECMS party not found for UUID: " + entry.getUuid()));

            if (Boolean.TRUE.equals(entry.getIsComplainant())) {

                Complainant complainant = new Complainant();
                complainant.setUuid(UUID.randomUUID());
                complainant.setName(ecmsParty.getName());
                complainant.setAppealNotice(notice);
                complainant.setCreatedBy("SYSTEM");

                Complainant saved = complainantRepository.save(complainant);

                if (firstComplainantId == null) {
                    firstComplainantId = saved.getId();
                }

            } else {

                Respondent respondent = new Respondent();
                respondent.setUuid(UUID.randomUUID());
                respondent.setName(ecmsParty.getName());
                respondent.setAppealNotice(notice);
                respondent.setCreatedBy("SYSTEM");

                Respondent saved = respondentRepository.save(respondent);

                if (firstRespondentId == null) {
                    firstRespondentId = saved.getId();
                }
            }
        }

        return new PartyIds(firstComplainantId, firstRespondentId);
    }

    private record PartyIds(Long firstComplainantId,
                            Long firstRespondentId) {}

    private void validateRoleFlags(ArrayUuids entry) {

        if (entry.getUuid() == null) {
            throw new JotException("Party UUID cannot be null.");
        }

        if (entry.getIsComplainant() == null || entry.getIsRespondent() == null) {
            throw new JotException(
                    "Role flags must be provided for UUID: " + entry.getUuid()
            );
        }

        if (entry.getIsComplainant().equals(entry.getIsRespondent())) {
            throw new JotException(
                    "Exactly one of isComplainant or isRespondent must be true for UUID: "
                            + entry.getUuid()
            );
        }
    }

    private Long getUserProfileId(String nidaNumber) {

        if (nidaNumber == null || nidaNumber.isBlank()) {
            return null;
        }

        UserDetailsBody userDetailsBody = userProfileService.extractEsbBody(
                efilingFeignClient.getUserProfileByNidaNumber(nidaNumber),
                "Failed to get user details for nidaNumber " + nidaNumber
        );

        if (userDetailsBody == null || userDetailsBody.getUserDetails() == null) {
            return null;
        }

        return userDetailsBody.getUserDetails().getProfileId();
    }

}
