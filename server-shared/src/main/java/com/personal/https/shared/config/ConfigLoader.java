package com.personal.https.shared.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Map;

//Loads configuration from a YAML file with environment variable overrides.
public class ConfigLoader {
    private static final ObjectMapper YAML_MAPPER = new ObjectMapper(new YAMLFactory())
            .registerModule(new JavaTimeModule());

    //Load configuration from the specified YAML file path.
    public static ServerConfig load(String filePath) throws IOException {
        File configFile = new File(filePath);
        ServerConfig config = YAML_MAPPER.readValue(configFile, ServerConfig.class);
        applyEnvironmentOverrides(config);
        return config;
    }

    //Load configuration from the default YAML file path.
    public static ServerConfig loadDefault() throws IOException {
        return load("application.yaml");
    }

    //Apply environment variable overrides to the configuration object.
    private static void applyEnvironmentOverrides(ServerConfig config) {
        Map<String, String> env = System.getenv();
        
        //Server Overrides
        overrideIfPresent(env, "SERVER_PORT", val -> config.getServer().setPort(Integer.parseInt(val)));
        overrideIfPresent(env, "SERVER_HOST", val -> config.getServer().setHost(val));
        overrideIfPresent(env, "SERVER_BACKLOG", val -> config.getServer().setBacklog(Integer.parseInt(val)));

        //TLS Overrides
        overrideIfPresent(env, "TLS_ENABLED", val -> config.getTls().setEnabled(Boolean.parseBoolean(val)));
        overrideIfPresent(env, "TLS_CERT_PATH", val -> config.getTls().getCert().setPath(val));
        overrideIfPresent(env, "TLS_CERT_KEY_PATH", val -> config.getTls().getCert().setKeyPath(val));

        //Limit Overrides
        overrideIfPresent(env, "LIMIT_MAX_CONNECTIONS", val -> config.getLimit().setMaxConnections(Integer.parseInt(val)));
        overrideIfPresent(env, "LIMIT_MAX_REQUESTS", val -> config.getLimit().setMaxRequests(Integer.parseInt(val)));

        //Rate Limit Overrides
        overrideIfPresent(env, "RATE_LIMIT_ENABLED", val -> config.getRateLimit().setEnabled(Boolean.parseBoolean(val)));

        //Metrics Overrides
        overrideIfPresent(env, "METRICS_ENABLED", val -> config.getMetrics().setEnabled(Boolean.parseBoolean(val)));
        overrideIfPresent(env, "METRICS_PORT", val -> config.getMetrics().setPort(Integer.parseInt(val)));

        //Logging Overrides
        overrideIfPresent(env, "LOGGING_LEVEL", val -> config.getLogging().setLevel(val));
        overrideIfPresent(env, "LOGGING_FILE_PATH", val -> config.getLogging().setFilePath(val));
        overrideIfPresent(env, "LOGGING_FORMAT", val -> config.getLogging().setFormat(val));

        //Profile Overrides
        overrideIfPresent(env, "PROFILES_ACTIVE", val -> config.getProfile().setActive(val));

    }

    @FunctionalInterface
    private interface ValueSetter {
        void set(String value);
    } 

    private static void overrideIfPresent(Map<String, String> env, String key, ValueSetter setter) {
        String value = env.get(key);
        if (value != null&& !value.isEmpty()) {
            setter.set(value);
        }
    }
}