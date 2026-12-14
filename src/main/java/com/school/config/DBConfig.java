package com.school.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages database configuration loaded from db.properties file or classpath.
 */
public class DBConfig {
    private static final Logger LOGGER = Logger.getLogger(DBConfig.class.getName());
    private static final String PROPERTIES_FILE = "db.properties";

    private static DBConfig instance;

    private String url;
    private String user;
    private String password;
    private String driver;

    private String fallbackUrl;
    private String fallbackUser;
    private String fallbackPassword;
    private String fallbackDriver;

    private boolean useFallback = false;

    private DBConfig() {
        loadProperties();
    }

    public static synchronized DBConfig getInstance() {
        if (instance == null) {
            instance = new DBConfig();
        }
        return instance;
    }

    private void loadProperties() {
        Properties props = new Properties();
        boolean loaded = false;

        // 1. Try loading from working directory external file first
        File externalFile = new File(PROPERTIES_FILE);
        if (externalFile.exists() && externalFile.isFile()) {
            try (InputStream in = new FileInputStream(externalFile)) {
                props.load(in);
                loaded = true;
                LOGGER.info("Loaded database configuration from external file: " + externalFile.getAbsolutePath());
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Failed to read external db.properties", e);
            }
        }

        // 2. Fall back to classpath
        if (!loaded) {
            try (InputStream in = getClass().getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
                if (in != null) {
                    props.load(in);
                    LOGGER.info("Loaded database configuration from classpath: " + PROPERTIES_FILE);
                } else {
                    LOGGER.warning("db.properties not found in classpath, using default configuration");
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Failed to read classpath db.properties", e);
            }
        }

        this.url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/school_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        this.user = props.getProperty("db.user", "root");
        this.password = props.getProperty("db.password", "");
        this.driver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");

        this.fallbackUrl = props.getProperty("db.fallback.url", "jdbc:h2:mem:school_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1");
        this.fallbackUser = props.getProperty("db.fallback.user", "sa");
        this.fallbackPassword = props.getProperty("db.fallback.password", "");
        this.fallbackDriver = props.getProperty("db.fallback.driver", "org.h2.Driver");
    }

    public String getActiveUrl() {
        return useFallback ? fallbackUrl : url;
    }

    public String getActiveUser() {
        return useFallback ? fallbackUser : user;
    }

    public String getActivePassword() {
        return useFallback ? fallbackPassword : password;
    }

    public String getActiveDriver() {
        return useFallback ? fallbackDriver : driver;
    }

    public boolean isUsingFallback() {
        return useFallback;
    }

    public void setUseFallback(boolean useFallback) {
        this.useFallback = useFallback;
        LOGGER.info("Database mode switched: useFallback=" + useFallback);
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDriver() {
        return driver;
    }

    public void setDriver(String driver) {
        this.driver = driver;
    }
}
