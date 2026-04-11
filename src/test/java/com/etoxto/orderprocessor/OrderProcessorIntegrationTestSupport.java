package com.etoxto.orderprocessor;

import liquibase.integration.spring.SpringLiquibase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MongoDBContainer;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        properties = {
                "spring.cache.type=none",
                "spring.kafka.listener.auto-startup=false",
                "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
                "spring.liquibase.enabled=false",
                "app.clickhouse.enabled=false",
                "management.otlp.metrics.export.enabled=false",
                "management.otlp.tracing.export.enabled=false",
                "spring.main.allow-bean-definition-overriding=true"
        }
)
@AutoConfigureMockMvc
public abstract class OrderProcessorIntegrationTestSupport {

    static final MongoDBContainer mongo = new MongoDBContainer("mongo:7.0");

    static {
        mongo.start();
    }

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        registry.add("spring.mongodb.uri", mongo::getReplicaSetUrl);

        registry.add("app.clickhouse.datasource.url", () -> "jdbc:clickhouse://localhost:8123/test");
        registry.add("app.clickhouse.datasource.username", () -> "test");
        registry.add("app.clickhouse.datasource.password", () -> "test");
        registry.add("app.clickhouse.datasource.driver-class-name", () -> "com.clickhouse.jdbc.ClickHouseDriver");
    }

    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean(name = "clickhouseLiquibase")
    SpringLiquibase clickhouseLiquibase;
}