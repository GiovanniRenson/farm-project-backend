package agri.tech.accessmanagementservice.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI openAPI(){
        return new OpenAPI().info(
                new Info()
                        .description("Mise sur pieds du service Identity & Access Management Service")
                        .summary("Identity & Access Management Service")
                        .title("Identity & Access Management Service")
                        .version("1.1.0")
                        .contact(new Contact()
                                .name("Giovanni Renson")
                                .email("njofangrenson@gmail.com")
                        )
        );
    }
}
