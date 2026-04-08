package com.etoxto.orderprocessor.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

import javax.sql.DataSource;

@Configuration
public class ClickHouseConfig {

    @Bean
    @ConfigurationProperties("app.clickhouse.datasource")
    public DataSourceProperties clickHouseDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    public DataSource clickHouseDataSource(
            @Qualifier("clickHouseDataSourceProperties")
            DataSourceProperties properties
    ) {
        return properties
                .initializeDataSourceBuilder()
                .build();
    }

    @Bean
    public JdbcClient clickHouseJdbcClient(
            @Qualifier("clickHouseDataSource")
            DataSource dataSource
    ) {
        return JdbcClient.create(dataSource);
    }
}
