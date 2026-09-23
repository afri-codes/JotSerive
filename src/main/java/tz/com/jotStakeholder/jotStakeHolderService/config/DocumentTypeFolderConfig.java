package tz.com.jotStakeholder.jotStakeHolderService.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Setter
@Getter
@Configuration
@ConfigurationProperties(prefix = "file.upload")
public class DocumentTypeFolderConfig {
    private String baseDir;
    private Map<String, String> paths;
}
