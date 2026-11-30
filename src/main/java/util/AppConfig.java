package util;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class AppConfig {


    private static final String BACKEND_URL =
        System.getenv().getOrDefault(
            "BACKEND_URL",
            "http://localhost:8080/club"
        );

    public static String getFrontendUrl() {
        String env = System.getenv("FRONTEND_URL");
        if (env != null && !env.isEmpty()) return env;
        String prop = leerPropiedad("FRONTEND_URL");
        return (prop != null && !prop.isEmpty()) ? prop.trim() : "http://localhost:3000";
    }
    
    public static String getBackendUrl() {
        return BACKEND_URL;
    }
    
    public static String getMpAccessToken() {
        String env = System.getenv("MP_ACCESS_TOKEN");
        if (env != null && !env.isEmpty()) return env;

        return leerPropiedad("MP_ACCESS_TOKEN");
    }

    private static String leerPropiedad(String clave) {
        Path archivo = Paths.get(System.getProperty("user.home"), "los_andes.properties");
        try (InputStream in = Files.newInputStream(archivo)) {
            Properties props = new Properties();
            props.load(in);
            return props.getProperty(clave);
        } catch (IOException e) {
            System.err.println("No se pudo leer " + archivo + ": " + e.getMessage());
            return null;
        }
    }
}