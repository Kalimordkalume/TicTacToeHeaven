package kalume.tictactoe.server.infrastructure.network;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import java.io.FileInputStream;
import java.security.KeyStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Factory class to initialize SSLContext from a KeyStore file.
 */
public class SslContextFactory {
    private static final Logger logger = LoggerFactory.getLogger(SslContextFactory.class);

    /**
     * Creates an SSLContext for the server using the specified keystore.
     */
    public static SSLContext createServerContext(String keystorePath, String password) throws Exception {
        logger.info("Initializing SSL context from keystore: {}", keystorePath);
        
        KeyStore ks = KeyStore.getInstance("PKCS12");
        try (FileInputStream fis = new FileInputStream(keystorePath)) {
            ks.load(fis, password.toCharArray());
        }

        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(ks, password.toCharArray());

        SSLContext context = SSLContext.getInstance("TLS");
        context.init(kmf.getKeyManagers(), null, null);
        
        logger.info("SSL Context initialized successfully with TLS.");
        return context;
    }
}
