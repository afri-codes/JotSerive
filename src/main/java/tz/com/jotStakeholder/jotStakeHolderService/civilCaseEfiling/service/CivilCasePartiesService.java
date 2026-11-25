package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service;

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
    public void addOrUpdateComplainants(List<CaseComplainantDto> dtos, Admission admission, AppealNotice appealNotice) {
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

            CaseComplainantDto dto = dtos.get(i);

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
    public void addOrUpdateRespondents(List<CaseRespondentDto> dtos, Admission admission, AppealNotice appealNotice) {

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

            CaseRespondentDto dto = dtos.get(i);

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




}
