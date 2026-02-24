package tz.com.jotStakeholder.jotStakeHolderService;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class JotStakeHolderServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(JotStakeHolderServiceApplication.class, args);
	}

}
