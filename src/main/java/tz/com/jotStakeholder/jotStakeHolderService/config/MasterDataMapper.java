package tz.com.jotStakeholder.jotStakeHolderService.config;

import org.springframework.stereotype.Component;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.UUID;
import java.util.function.Function;

@Component
public class MasterDataMapper {
    public <T> MasterDataResponseDto mapToResponse(
            T entity,
            Function<T, UUID> uuidGetter,
            Function<T, String> nameGetter
    ) {
        return new MasterDataResponseDto(
                uuidGetter.apply(entity),
                nameGetter.apply(entity)
        );
    }
}
