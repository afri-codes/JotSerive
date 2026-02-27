package tz.com.jotStakeholder.jotStakeHolderService.GateWay.auth;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@Setter
@Getter
@ConfigurationProperties(prefix = "gateway.auth")
public class GatewayAuthProperties {
    private String url;
    private String username;
    private String password;
}
