package tz.com.jotStakeholder.jotStakeHolderService.masterData;

public record PaginationMeta(
        int currentPage,
        Integer from,
        int lastPage,
        Integer nextPage,
        int perPage,
        Integer to,
        long total
) {
}
