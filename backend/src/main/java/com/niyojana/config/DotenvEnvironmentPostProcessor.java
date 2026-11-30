package com.niyojana.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Spring Boot EnvironmentPostProcessor that automatically discovers and loads a local .env file
 * into Spring Environment property sources during environment preparation.
 * 
 * Precedence Order (Standard 12-Factor compliant):
 * 1. Java System Properties (CLI / JVM -D)
 * 2. OS Environment Variables (System.getenv() / systemEnvironment) - Takes precedence over .env
 * 3. Local .env file (niyojanaDotenvProperties) - Takes precedence over application.yml defaults
 * 4. application.yml defaults (e.g. localhost fallback)
 * 
 * Never logs credentials or secrets to output streams.
 */
public class DotenvEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(DotenvEnvironmentPostProcessor.class);
    public static final String PROPERTY_SOURCE_NAME = "niyojanaDotenvProperties";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        File envFile = findDotenvFileStatic();
        if (envFile == null || !envFile.exists() || !envFile.canRead()) {
            return;
        }

        Map<String, Object> dotenvProps = loadPropertiesFromFileStatic(envFile);
        if (!dotenvProps.isEmpty()) {
            // Place .env property source right after systemEnvironment so that:
            // OS environment variables take precedence over .env, but .env takes precedence over application.yml
            if (environment.getPropertySources().contains(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME)) {
                environment.getPropertySources().addAfter(
                        StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                        new MapPropertySource(PROPERTY_SOURCE_NAME, dotenvProps)
                );
            } else {
                environment.getPropertySources().addLast(new MapPropertySource(PROPERTY_SOURCE_NAME, dotenvProps));
            }

            String mongoUri = (String) dotenvProps.get("MONGODB_URI");
            if (mongoUri != null) {
                String sanitizedUri = maskMongoUri(mongoUri);
                logger.info("Loaded MONGODB_URI from {}: {}", envFile.getPath(), sanitizedUri);
            }
        }
    }

    public static File findDotenvFileStatic() {
        String[] candidatePaths = {
                "backend/.env",
                ".env",
                "../backend/.env",
                "../.env",
                "../../backend/.env",
                "../../.env"
        };

        for (String path : candidatePaths) {
            File f = new File(path);
            if (f.exists() && f.isFile()) {
                return f;
            }
        }
        return null;
    }

    public static Map<String, Object> loadPropertiesFromFileStatic(File file) {
        Map<String, Object> props = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String key;
                String value;

                // Support bare connection string line
                if (line.startsWith("mongodb://") || line.startsWith("mongodb+srv://")) {
                    key = "MONGODB_URI";
                    value = line;
                } else if (line.contains("=")) {
                    int eqIdx = line.indexOf('=');
                    key = line.substring(0, eqIdx).trim();
                    value = line.substring(eqIdx + 1).trim();
                } else {
                    continue;
                }

                // Strip quotes if wrapped
                if ((value.startsWith("\"") && value.endsWith("\"")) ||
                    (value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1).trim();
                }

                // If MongoDB URI ends with a bare slash, append default database name
                if ("MONGODB_URI".equals(key)) {
                    if (value.endsWith("/")) {
                        value = value + "niyojana?retryWrites=true&w=majority";
                    } else if (value.contains(".mongodb.net") && !value.contains(".mongodb.net/")) {
                        value = value + "/niyojana?retryWrites=true&w=majority";
                    }
                }

                props.put(key, value);
            }
        } catch (Exception e) {
            logger.warn("Could not read .env file at {}: {}", file.getPath(), e.getMessage());
        }
        return props;
    }

    /**
     * Sanitizes MongoDB connection string by masking user credentials.
     */
    public static String maskMongoUri(String uri) {
        try {
            if (uri.contains("@")) {
                int protoIdx = uri.indexOf("://");
                int atIdx = uri.indexOf("@");
                if (protoIdx != -1 && atIdx > protoIdx) {
                    String prefix = uri.substring(0, protoIdx + 3);
                    String suffix = uri.substring(atIdx);
                    return prefix + "******:******" + suffix;
                }
            }
        } catch (Exception ignored) {
        }
        return "mongodb+srv://******:******@cluster0...";
    }

    @Override
    public int getOrder() {
        // Run after SystemEnvironmentPropertySource has been registered
        return Ordered.LOWEST_PRECEDENCE;
    }
}
