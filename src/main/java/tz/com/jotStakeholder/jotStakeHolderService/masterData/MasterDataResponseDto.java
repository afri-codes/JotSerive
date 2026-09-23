package tz.com.jotStakeholder.jotStakeHolderService.masterData;


import lombok.*;
import org.apache.kafka.common.Uuid;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MasterDataResponseDto {
    private UUID uuid;
    private String name;

}
