package kalume.tictactoe.server.infrastructure.network;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;

/**
 * Utility to automate the generation of a self-signed certificate if one is not found.
 */
public class KeyStoreGenerator {
    private static final Logger logger = LoggerFactory.getLogger(KeyStoreGenerator.class);
    private static final String KEYSTORE_FILE = "server-keystore.p12";
    private static final String STORE_PASS = "changeit";

    /**
     * Checks for the existence of the KeyStore and generates it using keytool if missing.
     */
    public static void ensureKeyStoreExists() throws IOException {
        File file = new File(KEYSTORE_FILE);
        if (file.exists()) {
            logger.info("Using existing KeyStore: {}", KEYSTORE_FILE);
            return;
        }

        logger.info("KeyStore not found at {}. Generating new self-signed certificate...", file.getAbsolutePath());

        String dname = "CN=TicTacToeServer, OU=Dev, O=Kalume, L=Torreblanca, S=Alicante, C=ES";
        
        ProcessBuilder pb = new ProcessBuilder(
            "keytool", "-genkeypair",
            "-alias", "tictactoe",
            "-keyalg", "RSA",
            "-keysize", "2048",
            "-storetype", "PKCS12",
            "-keystore", KEYSTORE_FILE,
            "-validity", "365",
            "-storepass", STORE_PASS,
            "-keypass", STORE_PASS,
            "-dname", dname
        );

        try {
            Process process = pb.inheritIO().start();
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new IOException("keytool failed with exit code " + exitCode);
            }
            logger.info("Self-signed certificate generated successfully: {}", KEYSTORE_FILE);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Certificate generation interrupted", e);
        }
    }

    public static String getKeystorePath() {
        return KEYSTORE_FILE;
    }

    public static String getPassword() {
        return STORE_PASS;
    }
}
