package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.AppealNotice;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.LegalPractitioner;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AppealNoticeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.LegalPractitionerRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.service.UserProfileService;
import tz.com.jotStakeholder.jotStakeHolderService.FeignClientService.EfilingFeignClient;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CaseLegalPractitionerDto;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
@AllArgsConstructor
@Slf4j
public class CivilLagalPractitionerService {

    private final LegalPractitionerRepository legalPractitionerRepository;
    private final AdmissionRepository admissionRepository;
    private final EfilingFeignClient efilingFeignClient;
    private final CivilAdmissionService admissionService;
    private final UserProfileService userProfileService;
    private final AppealNoticeRepository appealNoticeRepository;

    @Transactional
    public void addOrUpdateCaseLegalRepresentatives(List<CaseLegalPractitionerDto> dtos, Admission admission) {

        if (admission.getUuid() == null) {
            throw new JotException("Admission UUID cannot be null");
        }

        Optional<Admission> persistedAdmission = admissionRepository
                .findByUuid(admission.getUuid());


        if (dtos == null || dtos.isEmpty()) {
            return;
        }

        for (CaseLegalPractitionerDto dto : dtos) {

            String fullname = dto.getFullName();
            Long profileId = null;


            if (dto.getNidaNumber() != null && !dto.getNidaNumber().isBlank()) {

//                UserDetailsBody userDetailsBody = userProfileService.extractEsbBody(
//                        efilingFeignClient.getUserProfileByNidaNumber(dto.getNidaNumber()),
//                        "Failed to get user details for nidaNumber " + dto.getNidaNumber()
//                );
//
//                if (userDetailsBody != null && userDetailsBody.getUserDetails() != null) {
//
//                    UserProfileDto user = userDetailsBody.getUserDetails();
//
//                    fullname = user.getFirstname() + " " + user.getLastname();
//                    profileId = user.getProfileId();
//                }
            }

            LegalPractitioner legalPractitioner = new LegalPractitioner();
            legalPractitioner.setUuid(UUID.randomUUID());
            legalPractitioner.setRollNumber(dto.getRollNumber());
            legalPractitioner.setFullname(fullname);
            legalPractitioner.setQualification(dto.getQualification() != null ? dto.getQualification().toString() : null);
            legalPractitioner.setRepresenting(dto.getRepresenting() != null ? dto.getRepresenting().toString() : null);
            legalPractitioner.setPosition("POSITION");
            legalPractitioner.setAdmission(persistedAdmission.get());
            legalPractitioner.setCreatedBy(fullname);

            legalPractitionerRepository.save(legalPractitioner);
        }
    }

    @Transactional
    public void addOrUpdateCoaLegalRepresentatives(List<CaseLegalPractitionerDto> dtos, AppealNotice notice) {

        if (notice.getUuid() == null) {
            throw new JotException("Appeal notice UUID cannot be null");
        }

        Optional<AppealNotice> persistedAdmission = appealNoticeRepository
                .findByUuid(notice.getUuid());


        if (dtos == null || dtos.isEmpty()) {
            return;
        }

        for (CaseLegalPractitionerDto dto : dtos) {

            String fullname = dto.getFullName();
            Long profileId = null;


            if (dto.getNidaNumber() != null && !dto.getNidaNumber().isBlank()) {

//                UserDetailsBody userDetailsBody = userProfileService.extractEsbBody(
//                        efilingFeignClient.getUserProfileByNidaNumber(dto.getNidaNumber()),
//                        "Failed to get user details for nidaNumber " + dto.getNidaNumber()
//                );
//
//                if (userDetailsBody != null && userDetailsBody.getUserDetails() != null) {
//
//                    UserProfileDto user = userDetailsBody.getUserDetails();
//
//                    fullname = user.getFirstname() + " " + user.getLastname();
//                    profileId = user.getProfileId();
//                }
            }

            LegalPractitioner legalPractitioner = new LegalPractitioner();
            legalPractitioner.setUuid(UUID.randomUUID());
            legalPractitioner.setRollNumber(dto.getRollNumber());
            legalPractitioner.setFullname(fullname);
            legalPractitioner.setQualification(dto.getQualification() != null ? dto.getQualification().toString() : null);
            legalPractitioner.setRepresenting(dto.getRepresenting() != null ? dto.getRepresenting().toString() : null);
            legalPractitioner.setPosition("POSITION");
            legalPractitioner.setAppealNotice(notice);
            legalPractitioner.setCreatedBy(fullname);

            legalPractitionerRepository.save(legalPractitioner);
        }
    }

}
