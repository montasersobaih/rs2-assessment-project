package com.rs2.service.core.configuration;

import com.rs2.service.core.jackson.deserializer.StringToLowerCaseDeserializer;
import org.springframework.beans.factory.annotation.Autowired;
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

@Configuration("defaultBeansConfiguration")
public class BeansConfiguration {

    @Autowired
    void jsonMapper(JsonMapper.Builder builder) {
        builder.addModule(new SimpleModule("default-deserializers") {{
            addDeserializer(String.class, new StringToLowerCaseDeserializer());
        }});
    }
}
