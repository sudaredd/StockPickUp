package com.stockpickup.analyzer.service;

import com.stockpickup.analyzer.model.StockProposal;
import com.stockpickup.common.model.SectorContext;
import com.stockpickup.common.model.StockSnapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiAnalystServiceTest {

    @Test
    void testAnalyzeReturnsValidProposal() {
        ChatClient chatClient = mock(ChatClient.class);
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        when(builder.build()).thenReturn(chatClient);

        ChatClient.RequestSpec requestSpec = mock(ChatClient.RequestSpec.class);
        ChatClient.CallResponseSpec callResponseSpec = mock(ChatClient.CallResponseSpec.class);

        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callResponseSpec);

        StockProposal mockProposal = new StockProposal("NVDA", "BUY", "Strong AI sector growth", 95);
        when(callResponseSpec.entity(StockProposal.class)).thenReturn(mockProposal);

        AiAnalystService service = new AiAnalystService(builder);

        StockSnapshot snapshot = new StockSnapshot(
                "NVDA",
                new BigDecimal("120.50"),
                new BigDecimal("0.55"),
                new BigDecimal("0.10"),
                new BigDecimal("0.25"),
                SectorContext.AI_INFRASTRUCTURE
        );

        StockProposal result = service.analyze(snapshot);

        assertEquals("NVDA", result.ticker());
        assertEquals("BUY", result.action());
        assertEquals(95, result.confidenceScore());
    }
}
