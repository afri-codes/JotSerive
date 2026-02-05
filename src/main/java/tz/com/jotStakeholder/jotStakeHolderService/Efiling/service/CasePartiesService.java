package tz.com.jotStakeholder.jotStakeHolderService.Efiling.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ComplainantDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.RespondentDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Complainant;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Respondent;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.ComplainantRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.RespondentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Service
@AllArgsConstructor
@Slf4j
public class CasePartiesService {

    private final AdmissionRepository admissionRepository;
    private final ComplainantRepository complainantRepository;
    private final RespondentRepository respondentRepository;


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


}
