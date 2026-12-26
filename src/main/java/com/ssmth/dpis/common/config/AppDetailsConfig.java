package com.ssmth.dpis.common.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;

@Component
public class AppDetailsConfig implements ApplicationListener<ApplicationReadyEvent> {

    private static final Logger logger = LoggerFactory.getLogger(AppDetailsConfig.class);

    private final DataSource dataSource;

    public AppDetailsConfig(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
    	logger.info("========AppDetailsConfig class Started {}");
        Environment env = event.getApplicationContext().getEnvironment();
        String appName = env.getProperty("spring.application.name", "Application");
        String activeProfile = env.getProperty("spring.profiles.active", "default");
        String javaVersion = System.getProperty("java.version");
        String springBootVersion = SpringBootVersion.getVersion();
        String dbVersion = getDatabaseVersion();

        String host = env.getProperty("server.address", "localhost");
        String port = env.getProperty("server.port", "8080");
        String contextPath = env.getProperty("server.servlet.context-path", "/");
        String appUrl = "http://" + host + ":" + port + contextPath;

        logger.info("=============================================================================");
        logger.info("                Welcome to {}", appName);
        logger.info("");
        logger.info("                Java Version        :: {}", javaVersion);
        logger.info("                Spring Boot Version :: {}", springBootVersion);
        logger.info("                Database Version    :: {}", dbVersion);
        logger.info("                Active Profile      :: {}", activeProfile);
        logger.info("                Application URL     :: {}", appUrl);
        logger.info("=============================================================================");
    }

    private String getDatabaseVersion() {
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            return metaData.getDatabaseProductName() + " " + metaData.getDatabaseProductVersion();
        } catch (Exception e) {
            logger.error("Failed to get database version", e);
            return "Unknown";
        }
    }
}
