package com.etoxto.orderprocessor.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

@Configuration
@ConditionalOnProperty(value = "app.clickhouse.enabled", havingValue = "true", matchIfMissing = true)
public class ClickHouseConfig {

    @Bean
    public JdbcClient clickHouseJdbcClient(
            @Value("${app.clickhouse.datasource.url}") String url,
            @Value("${app.clickhouse.datasource.username}") String username,
            @Value("${app.clickhouse.datasource.password}") String password,
            @Value("${app.clickhouse.datasource.driver-class-name}") String driverClassName
    ) {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);
        ds.setDriverClassName(driverClassName);

        return JdbcClient.create(ds);
    }
}