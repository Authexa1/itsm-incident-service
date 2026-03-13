package com.itsm.incident.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

/**
 * Azure SQL (MS SQL Server) DataSource Configuration
 *
 * Connection string format for Azure VM deployment:
 *   jdbc:sqlserver://<VM_IP>:<PORT>;databaseName=<DB_NAME>;
 *
 * Required environment variables (or application.yml):
 *   AZURE_SQL_HOST      - VM IP or hostname, e.g. 20.10.1.55
 *   AZURE_SQL_PORT      - default 1433
 *   AZURE_SQL_DB        - database name, e.g. itsm_incidents
 *   AZURE_SQL_USER      - SQL user
 *   AZURE_SQL_PASSWORD  - SQL password
 *
 * HikariCP tuning for Azure SQL over network:
 *   - connectionTimeout: 30s (network latency buffer)
 *   - keepaliveTime: 5min  (prevent Azure firewall idle disconnects)
 *   - maxLifetime: 30min   (< Azure TCP idle timeout of 4min ... keep alive prevents drop)
 */
@Slf4j
@Configuration
@EnableJpaAuditing
@EnableJpaRepositories(basePackages = "com.itsm.incident.adapter.out.persistence.repository")
@EnableTransactionManagement
@org.springframework.context.annotation.Profile("!dev")  // skip in dev — Spring Boot auto-configures H2
public class DatabaseConfig {

    @Value("${azure.sql.host}")
    private String host;

    @Value("${azure.sql.port:1433}")
    private int port;

    @Value("${azure.sql.database}")
    private String database;

    @Value("${azure.sql.username}")
    private String username;

    @Value("${azure.sql.password}")
    private String password;

    @Value("${azure.sql.encrypt:true}")
    private boolean encrypt;

    @Value("${azure.sql.trustServerCertificate:false}")
    private boolean trustServerCertificate;

    @Bean
    @Primary
    public DataSource dataSource() {
        HikariConfig config = new HikariConfig();

        // JDBC URL for Azure SQL on Azure VM
        String jdbcUrl = String.format(
            "jdbc:sqlserver://%s:%d;databaseName=%s;encrypt=%s;trustServerCertificate=%s;loginTimeout=30;",
            host, port, database, encrypt, trustServerCertificate
        );

        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password);
        config.setDriverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

        // ── HikariCP Production Tuning ───────────────────────────────────────
        config.setPoolName("IncidentServiceHikariPool");
        config.setMinimumIdle(5);
        config.setMaximumPoolSize(20);
        config.setConnectionTimeout(30_000);        // 30 seconds
        config.setIdleTimeout(600_000);             // 10 minutes
        config.setMaxLifetime(1_800_000);           // 30 minutes
        config.setKeepaliveTime(300_000);           // 5 min keepalive (prevents Azure firewall drops)
        config.setConnectionTestQuery("SELECT 1");  // MS SQL ping query
        config.setValidationTimeout(5_000);         // 5 seconds

        // ── JPA / Hibernate Properties ───────────────────────────────────────
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        log.info("[DB] Connecting to Azure SQL: host={} port={} db={}", host, port, database);

        return new HikariDataSource(config);
    }
}
