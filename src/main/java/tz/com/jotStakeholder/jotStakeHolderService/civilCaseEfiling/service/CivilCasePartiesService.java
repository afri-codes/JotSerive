package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.service.UserProfileService;
import tz.com.jotStakeholder.jotStakeHolderService.FeignClientService.EfilingFeignClient;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
@AllArgsConstructor
@Slf4j
public class CivilCasePartiesService {

    private final AdmissionRepository admissionRepository;
    private final ComplainantRepository complainantRepository;
    private final RespondentRepository respondentRepository;
    private final EcmsPartyRepository ecmsCasePartyRepository;
    private final EfilingFeignClient efilingFeignClient;
    private final UserProfileService userProfileService;
    private final AppealNoticeRepository appealNoticeRepository;

    @Transactional
    public void addOrUpdateCaseComplainants(List<CaseComplainantDto> dtos, Admission admission, AppealNotice appealNotice) {
        if (dtos == null || dtos.isEmpty()) {
            return;
        }

        Admission persistedAdmission = null;
        AppealNotice persistedAppealNotice = null;

        if (admission != null) {

            if (admission.getUuid() == null) {
                throw new JotException("Admission UUID cannot be null");
            }

            persistedAdmission = admissionRepository.findByUuid(admission.getUuid()).orElseThrow(() ->
                            new JotException("Admission not found: " + admission.getUuid()));
        }

        if (appealNotice != null) {

            if (appealNotice.getUuid() == null) {
                throw new JotException("Appeal Notice UUID cannot be null");
            }

            persistedAppealNotice = appealNoticeRepository.findByUuid(appealNotice.getUuid()).orElseThrow(() ->
                            new JotException("Appeal Notice not found: " + appealNotice.getUuid()
                            )
                    );
        }

        if (persistedAdmission == null && persistedAppealNotice == null) {
            throw new JotException("Either Admission or Appeal Notice must be provided"
            );
        }

        Long firstComplainantId = null;

        for (int i = 0; i < dtos.size(); i++) {

            CaseComplainantDto dto = dtos.get(i);

            Complainant complainant = new Complainant();

            complainant.setUuid(UUID.randomUUID());

            if (persistedAdmission != null) {
                complainant.setAdmission(persistedAdmission);
            }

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

        if (persistedAdmission != null && firstComplainantId != null) {

            persistedAdmission.setComplainantId(firstComplainantId);

            admissionRepository.save(persistedAdmission);
        }

        if (persistedAppealNotice != null && firstComplainantId != null) {

            persistedAppealNotice.setComplainantId(firstComplainantId);

            appealNoticeRepository.save(persistedAppealNotice);
        }
    }

    @Transactional
    public void addOrUpdateCaseRespondents(List<CaseRespondentDto> dtos, Admission admission, AppealNotice appealNotice) {

        if (dtos == null || dtos.isEmpty()) {
            return;
        }

        Admission persistedAdmission = null;
        AppealNotice persistedAppealNotice = null;

        if (admission != null) {

            if (admission.getUuid() == null) {
                throw new JotException("Admission UUID cannot be null");
            }

            persistedAdmission = admissionRepository.findByUuid(admission.getUuid()).orElseThrow(() ->
                            new JotException("Admission not found: " + admission.getUuid()));
        }

        if (appealNotice != null) {

            if (appealNotice.getUuid() == null) {
                throw new JotException("Appeal Notice UUID cannot be null");
            }

            persistedAppealNotice = appealNoticeRepository.findByUuid(appealNotice.getUuid()).orElseThrow(() ->
                            new JotException("Appeal Notice not found: " + appealNotice.getUuid())
                    );
        }

        if (persistedAdmission == null && persistedAppealNotice == null) {
            throw new JotException("Either Admission or Appeal Notice must be provided");
        }

        Long firstRespondentId = null;

        for (int i = 0; i < dtos.size(); i++) {

            CaseRespondentDto dto = dtos.get(i);

            Respondent respondent = new Respondent();

            respondent.setUuid(UUID.randomUUID());

            respondent.setNin(dto.getNin());
            respondent.setName(dto.getName());
            respondent.setGender(dto.getGender() != null ? dto.getGender().toString() : null);
            respondent.setAge(dto.getAge());
            respondent.setMobile(dto.getMobile());
            respondent.setPostcode(dto.getPostcode());
            respondent.setEmail(dto.getEmail());
            respondent.setAppearedAs(dto.getAppearedAs() != null ? dto.getAppearedAs().toString() : null);
            respondent.setAddress(dto.getAddress());

            if (persistedAdmission != null) {
                respondent.setAdmission(persistedAdmission);
            }

            if (persistedAppealNotice != null) {
                respondent.setAppealNotice(persistedAppealNotice);
            }

            respondent.setCreatedBy("SYSTEM");

            Respondent saved = respondentRepository.save(respondent);

            if (i == 0) {
                firstRespondentId = saved.getId();
            }
        }

        if (persistedAdmission != null && firstRespondentId != null) {
            persistedAdmission.setRespondentId(firstRespondentId);
            admissionRepository.save(persistedAdmission);
        }

        if (persistedAppealNotice != null && firstRespondentId != null) {
            persistedAppealNotice.setRespondentId(firstRespondentId);
            appealNoticeRepository.save(persistedAppealNotice);
        }
    }

    @Transactional
    public void saveExistingParties(CivilApplicationDto dto, Admission admission) {

        if (admission == null || admission.getUuid() == null) {
            throw new JotException("Admission must be saved before adding existing parties.");
        }

        Optional<Admission> persistedAdmission = admissionRepository.findByUuid(admission.getUuid());

        Long firstComplainantId = null;
        Long firstRespondentId = null;

        if (dto.getExistingComplainants() != null &&
                dto.getExistingComplainants().getComplainantUuids() != null) {

           CivilPartyIds ids = processExistingEntries(
                    dto.getExistingComplainants().getComplainantUuids(),
                    persistedAdmission.get()
            );

            if (firstComplainantId == null) firstComplainantId = ids.firstComplainantId();
            if (firstRespondentId == null) firstRespondentId = ids.firstRespondentId();
        }

        // Process existing respondents wrapper
        if (dto.getExistingRespondents() != null &&
                dto.getExistingRespondents().getRespondentUuids() != null) {

            CivilPartyIds ids = processExistingEntries(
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
    private CivilPartyIds processExistingEntries(@NotNull List<ArrayPartiesUuids> entries, Admission admission) {

        Long firstComplainantId = null;
        Long firstRespondentId = null;

        for (ArrayPartiesUuids entry : entries) {

            validateCivilRoleFlags(entry);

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

        return new CivilPartyIds(firstComplainantId, firstRespondentId);
    }

    @Transactional
    private CivilPartyIds processCoaExistingEntries(List<ArrayPartiesUuids> entries, AppealNotice notice) {

        Long firstComplainantId = null;
        Long firstRespondentId = null;

        for (ArrayPartiesUuids entry : entries) {

            validateCivilRoleFlags(entry);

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

        return new CivilPartyIds(firstComplainantId, firstRespondentId);
    }

    private record CivilPartyIds(Long firstComplainantId,
                            Long firstRespondentId) {}

    private void validateCivilRoleFlags(ArrayPartiesUuids entry) {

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






}
