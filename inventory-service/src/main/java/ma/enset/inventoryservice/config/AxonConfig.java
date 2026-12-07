package ma.enset.inventoryservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.axonframework.serialization.Serializer;
import org.axonframework.serialization.json.JacksonSerializer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AxonConfig {

    /**
     * Serialiseur des commandes / requetes / reponses. Le typage par defaut conserve le type
     * des elements des collections : sans lui, une reponse List<ProductDTO> arrive sous forme
     * de List<LinkedHashMap> chez le demandeur.
     */
    @Bean
    @Qualifier("messageSerializer")
    public Serializer messageSerializer(ObjectMapper objectMapper) {
        return JacksonSerializer.builder()
                .objectMapper(objectMapper.copy())
                .defaultTyping()
                .build();
    }
}
