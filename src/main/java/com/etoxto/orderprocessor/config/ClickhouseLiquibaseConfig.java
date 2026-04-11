package com.etoxto.orderprocessor.config;

import liquibase.integration.spring.SpringLiquibase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

@Configuration
@ConditionalOnProperty(value = "app.clickhouse.enabled", havingValue = "true", matchIfMissing = true)
public class ClickhouseLiquibaseConfig {

    @Bean
    public SpringLiquibase clickhouseLiquibase(
            @Value("${app.clickhouse.datasource.url}") String url,
            @Value("${app.clickhouse.datasource.username}") String username,
            @Value("${app.clickhouse.datasource.password}") String password
    ) {
        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName("ru.yandex.clickhouse.ClickHouseDriver");
        ds.setUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);

        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(ds);
        liquibase.setChangeLog("classpath:db/clickhouse.changelog-master.yaml");
        liquibase.setShouldRun(true);
        liquibase.setDatabaseChangeLogTable("DATABASECHANGELOG_CH");
        liquibase.setDatabaseChangeLogLockTable("DATABASECHANGELOGLOCK_CH");
        return liquibase;
    }
}
