package tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.repository.InstitutionCodeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ApiEnvironment;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class CodeGenerator {
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generate_(ApiEnvironment environment) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);

        return environment.name().toLowerCase()
                + "_" + HexFormat.of().formatHex(bytes);
    }

    public static String generate(ApiEnvironment environment) {
        return environment.name().toUpperCase() + "-" + UUID.randomUUID();
    }
}


