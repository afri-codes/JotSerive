package tz.com.jotStakeholder.jotStakeHolderService.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI defineOpenApi() {
        Server server = new Server();
        server.setUrl("http://<address>:<port>");
        server.setDescription("Development");
        Contact cont = new Contact();
        cont.setName("Judiciary Of Tanzania");
        cont.setEmail("info@judiciary.go.tz");

        Info information = new Info()
                .title("StakeHolder Service API")
                .version("1.0")
                .description("This API exposes endpoints for stakeholders Service.")
                .contact(cont);
        return new OpenAPI().info(information).servers(List.of(server));
    }
}
