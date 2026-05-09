package com.stockpickup.analyzer.service;

import com.stockpickup.analyzer.model.StockProposal;
import com.stockpickup.common.model.SectorContext;
import com.stockpickup.common.model.StockSnapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiAnalystServiceTest {

    @Test
    void testAnalyzeReturnsValidProposal() {
        // 1. Mock ChatModel
        ChatModel chatModel = mock(ChatModel.class);
        
        // 2. Mock response as JSON (to be parsed by ChatClient.entity())
        String jsonResponse = """
                {
                  "ticker": "NVDA",
                  "action": "BUY",
                  "reasoning": "Strong AI sector growth",
                  "confidenceScore": 95
                }
                """;
        Generation generation = new Generation(new AssistantMessage(jsonResponse));
        ChatResponse chatResponse = new ChatResponse(List.of(generation));
        
        when(chatModel.call(any(Prompt.class))).thenReturn(chatResponse);
        when(chatModel.getDefaultOptions()).thenReturn(OpenAiChatOptions.builder().build());

        // 3. Use ChatClient.Builder with mock ChatModel
        ChatClient.Builder builder = ChatClient.builder(chatModel);
        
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
