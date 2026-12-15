package com.rs2.service.core.environment;

import java.io.IOException;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.io.ClassPathResource;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public final class EnvironmentPostProcessor implements org.springframework.boot.EnvironmentPostProcessor {

    private static final String RESOURCE_NAME = "common-core.yml";

    private static final String PROPERTY_SOURCE_NAME = "common-core";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        try {
            var resource = new ClassPathResource(RESOURCE_NAME);
            var propertySources = new YamlPropertySourceLoader().load(PROPERTY_SOURCE_NAME, resource);
            propertySources.forEach(environment.getPropertySources()::addLast);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load " + RESOURCE_NAME, ex);
        }
    }
}