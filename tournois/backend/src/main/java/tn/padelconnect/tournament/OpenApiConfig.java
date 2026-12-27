package tn.padelconnect.tournament;
import org.springframework.context.annotation.*;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {
    @Bean OpenAPI tournamentApi(){
        return new OpenAPI().info(new Info().title("PadelConnect — Tournament Service")
            .version("1.0.0").description("Tournois, inscriptions, calendrier, résultats et classement."));
    }
}
