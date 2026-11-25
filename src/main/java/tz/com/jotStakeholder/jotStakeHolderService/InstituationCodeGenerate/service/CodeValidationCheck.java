package tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.service;

import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.repository.InstitutionCodeRepository;

@Service
public class CodeValidationCheck {
    private final InstitutionCodeRepository institutionCodeRepository;

    public CodeValidationCheck( InstitutionCodeRepository institutionCodeRepository) {
        this.institutionCodeRepository = institutionCodeRepository;
    }

    public boolean isCodeValid(String apiKey) {
        return institutionCodeRepository
                .findByApiKeyAndActiveAndApprovedByNotNull(apiKey, true)
                .isPresent();
    }
}
