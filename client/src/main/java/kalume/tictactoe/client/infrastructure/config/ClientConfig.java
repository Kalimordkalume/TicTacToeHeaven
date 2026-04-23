package kalume.tictactoe.client.infrastructure.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Map;

public class ClientConfig {
    private static final Logger logger = LoggerFactory.getLogger(ClientConfig.class);
    
    private String host = "127.0.0.1";
    private int port = 8080;

    public ClientConfig() {
        loadConfig();
    }

    private void loadConfig() {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("config.yaml")) {
            if (inputStream != null) {
                Yaml yaml = new Yaml();
                Map<String, Object> data = yaml.load(inputStream);
                
                if (data != null && data.containsKey("server")) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> serverConfig = (Map<String, Object>) data.get("server");
                    if (serverConfig.containsKey("host")) {
                        this.host = (String) serverConfig.get("host");
                    }
                    if (serverConfig.containsKey("port")) {
                        this.port = (Integer) serverConfig.get("port");
                    }
                }
                logger.info("Loaded config from config.yaml: host={}, port={}", host, port);
            } else {
                logger.warn("config.yaml not found in resources. Using default connection parameters: host={}, port={}", host, port);
            }
        } catch (Exception e) {
            logger.error("Failed to load config.yaml. Using defaults. Error: {}", e.getMessage());
        }
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}
