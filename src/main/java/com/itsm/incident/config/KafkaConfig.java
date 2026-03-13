package com.itsm.incident.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import java.util.Map;

/**
 * Kafka Producer Configuration
 *
 * Supports both:
 *  - Azure Event Hubs (Kafka-compatible, SASL_SSL on port 9093)
 *  - Self-hosted Kafka on Azure VM (PLAINTEXT on port 9092)
 *
 * Required env variables:
 *   KAFKA_BOOTSTRAP_SERVERS  - e.g. itsm-eventhub.servicebus.windows.net:9093
 *                               or   <VM_IP>:9092
 *   KAFKA_SECURITY_PROTOCOL  - SASL_SSL (Azure Event Hubs) | PLAINTEXT (VM Kafka)
 *   KAFKA_SASL_MECHANISM     - PLAIN (Azure Event Hubs) | empty (VM Kafka)
 *   KAFKA_SASL_JAAS_CONFIG   - JAAS config for Azure Event Hubs (includes connection string)
 */
@Slf4j
@Configuration
@EnableKafka
public class KafkaConfig {

    @Value("${kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${kafka.security.protocol:PLAINTEXT}")
    private String securityProtocol;

    @Value("${kafka.sasl.mechanism:}")
    private String saslMechanism;

    @Value("${kafka.sasl.jaas.config:}")
    private String saslJaasConfig;

    @Bean
    public ProducerFactory<String, String> producerFactory() {
        Map<String, Object> props = new java.util.HashMap<>();

        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);

        // ── Reliability Settings ─────────────────────────────────────────────
        props.put(ProducerConfig.ACKS_CONFIG, "all");                  // wait for all ISR acknowledgments
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, "true");  // exactly-once producer
        props.put(ProducerConfig.RETRIES_CONFIG, 3);
        props.put(ProducerConfig.RETRY_BACKOFF_MS_CONFIG, 1000);
        props.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, 5);

        // ── Performance Settings ─────────────────────────────────────────────
        props.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);
        props.put(ProducerConfig.LINGER_MS_CONFIG, 5);
        props.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "snappy");
        props.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, 30000);

        // ── Azure Event Hubs / SASL_SSL ──────────────────────────────────────
        if ("SASL_SSL".equals(securityProtocol)) {
            props.put("security.protocol", securityProtocol);
            props.put("sasl.mechanism", saslMechanism.isEmpty() ? "PLAIN" : saslMechanism);
            props.put("sasl.jaas.config", saslJaasConfig);
            log.info("[Kafka] Using SASL_SSL — Azure Event Hubs mode");
        } else {
            props.put("security.protocol", "PLAINTEXT");
            log.info("[Kafka] Using PLAINTEXT — VM/local Kafka mode");
        }

        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    public KafkaTemplate<String, String> kafkaTemplate(ProducerFactory<String, String> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}
