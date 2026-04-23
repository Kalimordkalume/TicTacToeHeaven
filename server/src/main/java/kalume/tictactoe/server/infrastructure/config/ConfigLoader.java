package kalume.tictactoe.server.infrastructure.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

import java.io.InputStream;

public class ConfigLoader {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigLoader.class);
    private static final String DEFAULT_CONFIG = "config.yaml";

    /**
     * Loads the default server configuration from config.yaml.
     */
    public static ServerConfig loadServerConfig() {
        return loadServerConfig(DEFAULT_CONFIG);
    }

    /**
     * Loads the server configuration from a specific resource file.
     * @param fileName The name of the file in the classpath resources.
     */
    public static ServerConfig loadServerConfig(String fileName) {
        LoaderOptions options = new LoaderOptions();
        LOGGER.debug("Loading server configuration from {}", fileName);

        try (InputStream input = ConfigLoader.class
                .getClassLoader()
                .getResourceAsStream(fileName)) {

            if (input == null) {
                LOGGER.error("Config file not found: {}", fileName);
                throw new RuntimeException("Config file not found: " + fileName);
            }

            Yaml yaml = new Yaml(new Constructor(RootConfig.class, options));
            RootConfig rootConfig = yaml.load(input);

            if (rootConfig == null || rootConfig.getServerConfig() == null) {
                LOGGER.error("Config file {} is empty or invalid", fileName);
                throw new RuntimeException("Config file is empty or invalid: " + fileName);
            }

            ServerConfig serverConfig = rootConfig.getServerConfig();
            validate(serverConfig);

            LOGGER.info("Server configuration loaded successfully from {}", fileName);
            LOGGER.debug("Config values -> host: {}, port: {}, maxConnections: {}, backlogSize: {}",
                    serverConfig.getHost(),
                    serverConfig.getPort(),
                    serverConfig.getMaxConnections(),
                    serverConfig.getBacklogSize()
            );

            return serverConfig;

        } catch (Exception e) {
            LOGGER.error("Error loading {}", fileName, e);
            throw new RuntimeException("Error loading " + fileName, e);
        }
    }

    private static void validate(ServerConfig serverConfig) {
        if (serverConfig.getHost() == null || serverConfig.getHost().isEmpty()) {
            throw new IllegalArgumentException("server.host is required");
        }
        if (serverConfig.getPort() == null) {
            throw new IllegalArgumentException("server.port is required");
        }
        if (serverConfig.getMaxConnections() == null) {
            throw new IllegalArgumentException("server.maxConnections is required");
        }
        if (serverConfig.getBacklogSize() == null) {
            throw new IllegalArgumentException("server.backlogSize is required");
        }
        if (serverConfig.getPort() < 0 || serverConfig.getPort() > 65535) {
            throw new IllegalArgumentException("server.port is out of range | Actual Value: " + serverConfig.getPort());
        }
        if (serverConfig.getMaxConnections() <= 0 || serverConfig.getMaxConnections() > 10000) {
            throw new IllegalArgumentException("server.maxConnections is out of range | Actual Value: " + serverConfig.getMaxConnections());
        }
        if (serverConfig.getBacklogSize() <= 0 || serverConfig.getBacklogSize() > 5000) {
            throw new IllegalArgumentException("server.backlogSize is out of range | Actual Value: " + serverConfig.getBacklogSize());
        }
    }
}
