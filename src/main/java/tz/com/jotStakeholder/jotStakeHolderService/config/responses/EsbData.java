package tz.com.jotStakeholder.jotStakeHolderService.config.responses;

import lombok.Data;

import java.io.Serializable;

@Data
public class EsbData<T>  implements Serializable {
    private boolean success;
    private T esbBody;
    private String message;
}
