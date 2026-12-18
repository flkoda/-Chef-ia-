package chefai;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {
    private static final Properties properties = new Properties();

    static {
        try {
            InputStream in = ConfigLoader.class.getClassLoader().getResourceAsStream("config.properties");
            if (in != null) {
                try (InputStream stream = in) {
                    properties.load(stream);
                }
            } else {
                File arquivoLocal = new File("config.properties");
                if (!arquivoLocal.exists()) {
                    throw new IOException("Arquivo 'config.properties' não encontrado no classpath nem na pasta raiz.\n"
                            + "Copie 'config.example.properties' para 'config.properties' na pasta raiz do projeto.");
                }
                try (InputStream stream = new FileInputStream(arquivoLocal)) {
                    properties.load(stream);
                }
            }
        } catch (IOException e) {
            System.err.println("ERRO CRÍTICO: Não foi possível carregar as configurações.");
            System.err.println(e.getMessage());
            throw new RuntimeException("Falha ao inicializar ConfigLoader", e);
        }
    }

    public static String getProperty(String key) {
        return properties.getProperty(key);
    }

    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public static int getIntProperty(String key, int defaultValue) {
        String val = properties.getProperty(key);
        if (val == null) return defaultValue;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static double getDoubleProperty(String key, double defaultValue) {
        String val = properties.getProperty(key);
        if (val == null) return defaultValue;
        try {
            return Double.parseDouble(val.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
