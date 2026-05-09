package com.stockpickup.analyzer.service;

import com.stockpickup.analyzer.model.StockProposal;
import com.stockpickup.common.model.StockSnapshot;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiAnalystService {

    private final ChatClient chatClient;

    public AiAnalystService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public StockProposal analyze(StockSnapshot snapshot) {
        String promptText = String.format(
            "Analyze the following stock data and provide a recommendation (BUY, SELL, HOLD).\n" +
            "Ticker: %s\nSector: %s\nPrice: %s\nRevenue Growth: %s\nDebt-to-Equity: %s\nCapex Growth: %s\n\n" +
            "Respond strictly with the structured fields.",
            snapshot.ticker(), snapshot.sector(), snapshot.price(), snapshot.revenueGrowth(), snapshot.debtToEquity(), snapshot.capexGrowth()
        );

        return chatClient.prompt()
                .user(promptText)
                .call()
                .entity(StockProposal.class);
    }
}
