package tz.com.jotStakeholder.jotStakeHolderService.GateWay.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GatewayAuthResponse {
    @JsonProperty("en_message")
    private String message;
    private String uuid;
    private String organization;
    @JsonProperty("access_token")
    private String accessToken;
}
