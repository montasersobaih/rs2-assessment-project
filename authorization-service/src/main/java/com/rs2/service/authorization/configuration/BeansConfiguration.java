package com.rs2.service.authorization.configuration;

import com.rs2.service.authorization.configuration.properties.JwtProperties;
import com.rs2.service.authorization.model.Role;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.InjectableValues;
import tools.jackson.databind.json.JsonMapper;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 07-12-2026
 * @since 1.0.0
 */

@Configuration
public class BeansConfiguration {

    @Autowired
    void configure(JsonMapper.Builder builder) {
        builder.injectableValues(new InjectableValues.Std(Map.of("defaultRole", Role.USER)));
    }
}
