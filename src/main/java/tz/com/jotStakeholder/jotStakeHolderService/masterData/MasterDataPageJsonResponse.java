package tz.com.jotStakeholder.jotStakeHolderService.masterData;

import java.util.List;

public record MasterDataPageJsonResponse(
        List<MasterDataResponseDto> details,
        int current_page,
        int from,
        int last_page,
        int per_page,
        int to,
        long total
) {
}
