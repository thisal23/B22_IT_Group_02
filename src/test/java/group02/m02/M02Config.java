package group02.m02;

import java.io.InputStream;
import java.util.Properties;

/** Reads m02.properties. A -Dkey=value on the command line wins over the file. */
public final class M02Config {
    private static final Properties FILE = new Properties();

    static {
        try (InputStream in = M02Config.class.getResourceAsStream("/m02.properties")) {
            FILE.load(in);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot read m02.properties", e);
        }
    }

    public static String get(String key) {
        return System.getProperty(key, FILE.getProperty(key));
    }

    private M02Config() {
    }
}
