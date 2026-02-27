package tz.com.jotStakeholder.jotStakeHolderService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;
import tz.com.jotStakeholder.jotStakeHolderService.GateWay.auth.GatewayAuthProperties;

@EnableFeignClients
@SpringBootApplication
@EnableCaching
@EnableConfigurationProperties(GatewayAuthProperties.class)
public class JotStakeHolderServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(JotStakeHolderServiceApplication.class, args);
	}

}
