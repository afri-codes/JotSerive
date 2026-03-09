package tz.com.jotStakeholder.jotStakeHolderService.Efiling.service;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.CaseDetailsDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.PartiesResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.UserDetailsBody;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.EcmsCaseParty;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.EcmsCases;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.EcmsCaseRepository;
import tz.com.jotStakeholder.jotStakeHolderService.FeignClientService.EfilingFeignClient;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.PartyRole;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CaseCacheService {

    private final EcmsCaseRepository ecmsCaseRepository;
    private final EfilingFeignClient efilingFeignClient;
    private final AdmissionService admissionService;
    private final CasePartiesService casePartiesService;

    @Async
    @Transactional
    public void saveCaseAsync(CaseDetailsDto dto) {

        EcmsCases ecmsCase = new EcmsCases();

        ecmsCase.setCaseReference(dto.getCaseReference());
        ecmsCase.setFilingDate(dto.getFilingDate());
        ecmsCase.setCaseNo(dto.getCaseNo());
        ecmsCase.setCaseCode(dto.getCaseCode());
        ecmsCase.setCourt(dto.getCourt());
        ecmsCase.setCourtLevel(dto.getCourtLevel());
        ecmsCase.setCaseType(dto.getCaseType());
        ecmsCase.setCaseSubtype(dto.getCaseSubtype());
        ecmsCase.setCreatedBy("System");

        List<EcmsCaseParty> parties = new ArrayList<>();

        for (PartiesResponseDto p : dto.getComplainants()) {
            EcmsCaseParty party = new EcmsCaseParty();
            party.setExternalId(p.getId());
            party.setName(p.getName());
            party.setRole(PartyRole.complainant);
            party.setEcmsCase(ecmsCase);
            party.setCreatedBy("System");
            parties.add(party);
        }
        for (PartiesResponseDto p : dto.getRespondents()) {
            EcmsCaseParty party = new EcmsCaseParty();
            party.setExternalId(p.getId());
            party.setName(p.getName());
            party.setRole(PartyRole.respondent);
            party.setEcmsCase(ecmsCase);
            party.setCreatedBy("System");
            parties.add(party);
        }
        ecmsCase.setParties(parties);
        ecmsCaseRepository.save(ecmsCase);
    }

}