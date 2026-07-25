package com.arogyam.doctor.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

@Configuration
public class DatabaseInitializer {

    @Bean
    public boolean ensureDatabaseExists(
            @Value("${spring.datasource.url}") String dbUrl,
            @Value("${spring.datasource.username}") String username,
            @Value("${spring.datasource.password}") String password) {
        try {
            int lastSlash = dbUrl.lastIndexOf('/');
            String baseUrl = dbUrl.substring(0, lastSlash + 1) + "postgres";
            String dbName = dbUrl.substring(lastSlash + 1);

            try (Connection conn = DriverManager.getConnection(baseUrl, username, password);
                 Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE " + dbName);
            }
        } catch (Exception ignored) {
            // Database already exists
        }
        return true;
    }
}
