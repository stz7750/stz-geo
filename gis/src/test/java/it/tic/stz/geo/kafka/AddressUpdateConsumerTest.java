/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.kafka
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 11. 11.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/11/11 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.kafka;

import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import it.tic.stz.geo.web.consumer.AddressUpdateConsumer;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

@EmbeddedKafka(partitions = 1, topics = "test-topic")
public class AddressUpdateConsumerTest {
    
    @Test
    @DisplayName("kafka 수신 테스트")
    void kafkaProducer(EmbeddedKafkaBroker broker) throws Exception {
        var producerFactory =
            new DefaultKafkaProducerFactory<String, String>(
                KafkaTestUtils.producerProps(broker),
                new StringSerializer(),
                new StringSerializer()
            );

        var consumerFactory =
            new DefaultKafkaConsumerFactory<String, String>(
                KafkaTestUtils.consumerProps(broker, "test-group", false),
                new StringDeserializer(),
                new StringDeserializer()
            );

        try (
            Producer<String, String> producer =
                producerFactory.createProducer();
            Consumer<String, String> consumer =
                consumerFactory.createConsumer()
        ) {
            // Consumer를 테스트 토픽에 연결
            broker.consumeFromAnEmbeddedTopic(consumer, "test-topic");

            // 메시지 발행 및 브로커 저장 확인
            producer.send(
                new ProducerRecord<>("test-topic", "hello kafka")
            ).get(10, TimeUnit.SECONDS);

            // 메시지 수신
            var record =
                KafkaTestUtils.getSingleRecord(consumer, "test-topic");

            // 내용 확인
            assertEquals("hello kafka", record.value());
        } finally {
            producerFactory.destroy();
        }
    }
}
