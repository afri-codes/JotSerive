package tz.com.jotStakeholder.jotStakeHolderService.masterData;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MasterDataResponseDto {
    private UUID uuid;
    private String name;
}
