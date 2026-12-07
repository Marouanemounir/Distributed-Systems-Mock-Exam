package ma.enset.customerservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Verifie que la configuration provient bien du config-service (POST /actuator/refresh pour recharger). */
@RestController
@RefreshScope
public class ConfigTestController {

    @Value("${global.params.environment:local}")
    private String environment;

    @Value("${spring.datasource.url:none}")
    private String datasourceUrl;

    @GetMapping("/config-test")
    public Map<String, String> config() {
        return Map.of("environment", environment, "datasource", datasourceUrl);
    }
}
