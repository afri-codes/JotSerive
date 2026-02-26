package tz.com.jotStakeholder.jotStakeHolderService.config.responses;

import lombok.Data;

import java.io.Serializable;

@Data
public class EsbResponse<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    private EsbData<T> data;
    private String signature;
}
