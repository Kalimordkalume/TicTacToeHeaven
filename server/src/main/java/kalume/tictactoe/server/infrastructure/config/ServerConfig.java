package kalume.tictactoe.server.infrastructure.config;

public class ServerConfig {
    private String host = "localhost";
    private Integer port = 8080;
    private Integer maxConnections = 5000;
    private Integer backlogSize = 1000;

    public String getHost() {
        return host;
    }

    public Integer getPort() {
        return port;
    }

    public Integer getMaxConnections() {
        return maxConnections;
    }

    public Integer getBacklogSize() {
        return backlogSize;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public void setMaxConnections(Integer maxConnections) {
        this.maxConnections = maxConnections;
    }

    public void setBacklogSize(Integer backlogSize) {
        this.backlogSize = backlogSize;
    }
}
