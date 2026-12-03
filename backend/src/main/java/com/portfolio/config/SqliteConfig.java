package com.portfolio.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class SqliteConfig {

    @Bean
    public DataSource dataSource(AppProperties properties) {
        Path dbFile = resolveDbPath(properties.getDbPath());
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setDriverClassName("org.sqlite.JDBC");
        dataSource.setJdbcUrl("jdbc:sqlite:" + dbFile.toAbsolutePath());
        dataSource.setMaximumPoolSize(1);
        dataSource.setConnectionInitSql("PRAGMA foreign_keys = ON");
        dataSource.setPoolName("sqlite-pool");
        return dataSource;
    }

    private Path resolveDbPath(String configured) {
        Path userDir = Path.of(System.getProperty("user.dir"));
        Path[] candidates = new Path[] {
                configured == null ? null : Path.of(configured),
                userDir.resolve("5003_project.db"),
                userDir.resolve("../5003_project.db"),
                userDir.getParent() == null ? null : userDir.getParent().resolve("5003_project.db")
        };
        for (Path candidate : candidates) {
            if (candidate != null && Files.exists(candidate)) {
                return candidate.toAbsolutePath().normalize();
            }
        }
        throw new IllegalStateException(
                "SQLite database not found. Set app.db-path or place 5003_project.db in the project root. user.dir=" + userDir
        );
    }
}
