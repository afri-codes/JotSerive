package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto;

import java.time.LocalDate;

public record CoANoticeDetailsDto(
        LocalDate filingDate,
        String noticeReference,
        String courtName,
        QuasiTribunalsDetailsDto quasiTribunalsDetailsDto,
        PartiesDto parties
) {
}
