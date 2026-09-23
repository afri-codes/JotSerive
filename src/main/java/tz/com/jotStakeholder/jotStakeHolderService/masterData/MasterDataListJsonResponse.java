package tz.com.jotStakeholder.jotStakeHolderService.masterData;

import java.util.List;

public record MasterDataListJsonResponse(
        List<MasterDataResponseDto> data,
        PaginationMeta meta
        ) { }
