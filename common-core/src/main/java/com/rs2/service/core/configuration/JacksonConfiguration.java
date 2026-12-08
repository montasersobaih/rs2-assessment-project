package com.rs2.service.core.configuration;

import com.rs2.service.core.jackson.deserializer.StringToLowerCaseDeserializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

@Configuration
public class JacksonConfiguration {

    @Bean
    JsonMapper jackson() {
        return JsonMapper
                .builder()
                .addModules(new SimpleModule() {{
                    addDeserializer(String.class, new StringToLowerCaseDeserializer());
                }})
                .build();
    }
}
