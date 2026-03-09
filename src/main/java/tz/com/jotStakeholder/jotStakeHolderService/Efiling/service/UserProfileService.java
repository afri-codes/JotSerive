package tz.com.jotStakeholder.jotStakeHolderService.Efiling.service;


import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.AdmissionNature;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.CaseExemption;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.ReplySubmission;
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
public class UserProfileService {

    private final EfilingFeignClient efilingFeignClient;



    public Long getUserProfileId(String nidaNumber) {

        if (nidaNumber == null || nidaNumber.isBlank()) {
            return null;
        }

        UserDetailsBody userDetailsBody = extractEsbBody(
                efilingFeignClient.getUserProfileByNidaNumber(nidaNumber),
                "Failed to get user details for nidaNumber " + nidaNumber
        );

        if (userDetailsBody == null || userDetailsBody.getUserDetails() == null) {
            return null;
        }

        return userDetailsBody.getUserDetails().getProfileId();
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


}
