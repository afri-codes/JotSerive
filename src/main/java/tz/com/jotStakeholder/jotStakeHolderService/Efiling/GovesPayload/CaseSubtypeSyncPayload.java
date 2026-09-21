package tz.com.jotStakeholder.jotStakeHolderService.Efiling.GovesPayload;


import java.time.OffsetDateTime;

public record CaseSubtypeSyncPayload(
         String requestId,
         String event,
         OffsetDateTime timestamp,
         String source,
         String target,
        CaseSubtypeData data
) { }
