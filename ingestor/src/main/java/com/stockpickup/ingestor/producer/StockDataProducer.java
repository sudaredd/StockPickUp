package com.stockpickup.ingestor.producer;

import com.stockpickup.common.model.StockSnapshot;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class StockDataProducer {

    private static final Logger log = LoggerFactory.getLogger(StockDataProducer.class);

    private final KafkaTemplate<String, StockSnapshot> kafkaTemplate;
    private static final String TOPIC = "stock-snapshots";

    public StockDataProducer(KafkaTemplate<String, StockSnapshot> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendSnapshot(StockSnapshot snapshot) {
        kafkaTemplate.send(TOPIC, snapshot.ticker(), snapshot)
            .whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Sent snapshot for {}", snapshot.ticker());
                } else {
                    log.error("Failed to send snapshot for {}", snapshot.ticker(), ex);
                }
            });
    }
}
