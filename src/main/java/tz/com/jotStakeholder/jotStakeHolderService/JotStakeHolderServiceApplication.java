package tz.com.jotStakeholder.jotStakeHolderService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
public class JotStakeHolderServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(JotStakeHolderServiceApplication.class, args);
	}

}
