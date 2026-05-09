package com.stockpickup.analyzer.consumer;

import com.stockpickup.analyzer.model.StockProposal;
import com.stockpickup.analyzer.service.AiAnalystService;
import com.stockpickup.analyzer.service.TechnicalAnalysisService;
import com.stockpickup.common.model.SectorContext;
import com.stockpickup.common.model.StockSnapshot;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class StockAnalysisConsumer {

    private static final Logger log = LoggerFactory.getLogger(StockAnalysisConsumer.class);

    private final TechnicalAnalysisService technicalAnalysisService;
    private final AiAnalystService aiAnalystService;

    public StockAnalysisConsumer(TechnicalAnalysisService technicalAnalysisService, AiAnalystService aiAnalystService) {
        this.technicalAnalysisService = technicalAnalysisService;
        this.aiAnalystService = aiAnalystService;
    }

    @KafkaListener(topics = "stock-snapshots", groupId = "analyzer-group")
    public void consume(StockSnapshot snapshot) {
        // 1. Filter by sector
        if (snapshot.sector() != SectorContext.AI_INFRASTRUCTURE && snapshot.sector() != SectorContext.TECHNOLOGY) {
            log.info("Skipping AI analysis for {} (Sector: {})", snapshot.ticker(), snapshot.sector());
            return;
        }

        // 2. Filter by RSI < 70
        if (!technicalAnalysisService.isRsiBelow(snapshot.ticker(), snapshot.price().doubleValue(), 70.0)) {
            log.info("Skipping AI analysis for {} (RSI >= 70)", snapshot.ticker());
            return;
        }

        // 3. AI Analysis
        log.info("Triggering AI analysis for {}...", snapshot.ticker());
        try {
            StockProposal proposal = aiAnalystService.analyze(snapshot);
            log.info("AI Proposal: {}", proposal);
        } catch (Exception e) {
            log.error("Failed AI analysis for {}: {}", snapshot.ticker(), e.getMessage());
        }
    }
}
