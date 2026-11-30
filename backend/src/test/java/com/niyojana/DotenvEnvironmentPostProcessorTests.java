package com.niyojana;

import com.niyojana.config.DotenvEnvironmentPostProcessor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class DotenvEnvironmentPostProcessorTests {

    @BeforeEach
    @AfterEach
    void cleanSystemProperty() {
        System.clearProperty("MONGODB_URI");
    }

    @Test
    @DisplayName("Verify DotenvEnvironmentPostProcessor loads backend .env and sets property in environment")
    void testDotenvProcessorLoadsProperties() {
        DotenvEnvironmentPostProcessor processor = new DotenvEnvironmentPostProcessor();
        ConfigurableEnvironment environment = new StandardEnvironment();
        SpringApplication application = new SpringApplication();

        processor.postProcessEnvironment(environment, application);

        String mongoUri = environment.getProperty("MONGODB_URI");
        assertNotNull(mongoUri, "MONGODB_URI should be loaded into Spring Environment from .env");
        assertTrue(mongoUri.startsWith("mongodb"), "MONGODB_URI must be a valid MongoDB URI");
        assertFalse(mongoUri.contains("localhost:27017"), "Atlas URI from .env must take precedence over localhost default");
    }

    @Test
    @DisplayName("Verify OS Environment variables strictly take precedence over .env file")
    void testOsEnvironmentPrecedenceOverDotenv() {
        DotenvEnvironmentPostProcessor processor = new DotenvEnvironmentPostProcessor();
        ConfigurableEnvironment environment = new StandardEnvironment();
        SpringApplication application = new SpringApplication();

        // Simulate an OS environment variable present in systemEnvironment
        String osProvidedUri = "mongodb://os-env-override:27017/niyojana_override";
        environment.getPropertySources().replace(
                StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                new MapPropertySource(
                        StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                        Collections.singletonMap("MONGODB_URI", osProvidedUri)
                )
        );

        processor.postProcessEnvironment(environment, application);

        String resolvedUri = environment.getProperty("MONGODB_URI");
        assertEquals(osProvidedUri, resolvedUri,
                "OS environment variables (systemEnvironment) MUST take precedence over local .env file");
    }
}
