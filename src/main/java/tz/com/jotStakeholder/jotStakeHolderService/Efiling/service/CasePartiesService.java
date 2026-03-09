package tz.com.jotStakeholder.jotStakeHolderService.Efiling.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Complainant;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.EcmsCaseParty;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Respondent;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.ComplainantRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.EcmsPartyRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.RespondentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.FeignClientService.EfilingFeignClient;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
@AllArgsConstructor
@Slf4j
public class CasePartiesService {

    private final AdmissionRepository admissionRepository;
    private final ComplainantRepository complainantRepository;
    private final RespondentRepository respondentRepository;
    private final EcmsPartyRepository ecmsCasePartyRepository;
    private final EfilingFeignClient efilingFeignClient;
    private final AdmissionService admissionService;
    private final UserProfileService userProfileService;


    @Transactional
    public void addOrUpdateComplainants(List<ComplainantDto> dtos, Admission admission) {

        if (admission.getUuid() == null) {
            throw new JotException("Admission UUID cannot be null");
        }


        Admission persistedAdmission = admissionRepository.findByUuid(admission.getUuid()).orElseThrow(() -> new JotException("Admission not found for UUID: " + admission.getId()));

        if (dtos == null || dtos.isEmpty()) {
            return;
        }

        Long firstComplainantId = null;

        for (int i = 0; i < dtos.size(); i++) {
            ComplainantDto dto = dtos.get(i);
            Complainant complainant = new Complainant();
            complainant.setUuid(UUID.randomUUID());
            complainant.setAdmission(persistedAdmission);
            complainant.setName(dto.getInstitutionName());
            complainant.setMobile(dto.getMobile());
            complainant.setPostcode(dto.getPostcode());
            complainant.setEmail(dto.getEmail());
            complainant.setAppearedAs(dto.getAppearedAs().toString());
            complainant.setAddress(dto.getAddress());
            complainant.setCreatedBy("SYSTEM");
            Complainant saved = complainantRepository.save(complainant);
            if (i == 0) {
                firstComplainantId = saved.getId();
            }
        }
        log.info("First Complainant ID: {}", firstComplainantId);
        if (firstComplainantId != null) {
            persistedAdmission.setComplainantId(firstComplainantId);
            admissionRepository.save(persistedAdmission);
        }
    }


    @Transactional
    public void addOrUpdateRespondents(List<RespondentDto> dtos, Admission admission) {

        if (admission.getUuid() == null) {
            throw new JotException("Admission UUID cannot be null");
        }

        Admission existingAdmission = admissionRepository.findByUuid(admission.getUuid())
                .orElseThrow(() -> new JotException("Admission not found for UUID: " + admission.getId()));

        List<Respondent> savedRespondents = new ArrayList<>();

        if (dtos == null || dtos.isEmpty()) {
            return;
        }


        Long firstRespondentd = null;

        for (int i = 0; i < dtos.size(); i++) {
            RespondentDto dto = dtos.get(i);
            Respondent respondent = new Respondent();
            respondent.setUuid(UUID.randomUUID());
            respondent.setNin(dto.getNin());
            respondent.setName(dto.getName());
            respondent.setGender(dto.getGender().toString());
            respondent.setAge(dto.getAge());
            respondent.setMobile(dto.getMobile());
            respondent.setPostcode(dto.getPostcode());
            respondent.setEmail(dto.getEmail());
            respondent.setAppearedAs(dto.getAppearedAs().toString());
            respondent.setAddress(dto.getAddress());
            respondent.setAdmission(existingAdmission);
            respondent.setCreatedBy("SYSTEM");
            Respondent saved = respondentRepository.save(respondent);
            if (i == 0) {
                firstRespondentd = saved.getId();
            }
        }
        if (firstRespondentd != null) {
            existingAdmission.setRespondentId(firstRespondentd);
            admissionRepository.save(existingAdmission);
        }
    }

    @Transactional
    public void saveExistingParties(ApplicationDto dto, Admission admission) {

        if (admission == null || admission.getUuid() == null) {
            throw new JotException("Admission must be saved before adding existing parties.");
        }

        Admission persistedAdmission = admissionRepository.findByUuid(admission.getUuid())
                .orElseThrow(() -> new JotException("Admission not found."));

        Long firstComplainantId = null;
        Long firstRespondentId = null;

        // Process existing complainants wrapper
        if (dto.getExistingComplainants() != null &&
                dto.getExistingComplainants().getComplainantUuids() != null) {

            PartyIds ids = processExistingEntries(
                    dto.getExistingComplainants().getComplainantUuids(),
                    persistedAdmission
            );

            if (firstComplainantId == null) firstComplainantId = ids.firstComplainantId();
            if (firstRespondentId == null) firstRespondentId = ids.firstRespondentId();
        }

        // Process existing respondents wrapper
        if (dto.getExistingRespondent() != null &&
                dto.getExistingRespondent().getRespondentUuids() != null) {

            PartyIds ids = processExistingEntries(
                    dto.getExistingRespondent().getRespondentUuids(),
                    persistedAdmission
            );

            if (firstComplainantId == null) firstComplainantId = ids.firstComplainantId();
            if (firstRespondentId == null) firstRespondentId = ids.firstRespondentId();
        }

        // Update admission with first IDs
        if (firstComplainantId != null) {
            persistedAdmission.setComplainantId(firstComplainantId);
        }

        if (firstRespondentId != null) {
            persistedAdmission.setRespondentId(firstRespondentId);
        }

        admissionRepository.save(persistedAdmission);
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
