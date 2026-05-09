package com.stockpickup.analyzer.service;

import org.springframework.stereotype.Service;
import org.ta4j.core.BarSeries;
import org.ta4j.core.BaseBarSeriesBuilder;
import org.ta4j.core.indicators.RSIIndicator;
import org.ta4j.core.indicators.helpers.ClosePriceIndicator;

import java.time.ZonedDateTime;
import java.time.Duration;

@Service
public class TechnicalAnalysisService {

    public boolean isRsiBelow(String ticker, double currentPrice, double threshold) {
        // Since we don't have historical data yet, we'll mock a BarSeries
        BarSeries series = new BaseBarSeriesBuilder().withName(ticker).build();

        ZonedDateTime time = ZonedDateTime.now().minusDays(14);
        
        // Add 13 days of mock data (simulating a slight rise to get a stable RSI around ~60)
        double simulatedPrice = currentPrice * 0.9;
        for (int i = 0; i < 13; i++) {
            simulatedPrice += (currentPrice - simulatedPrice) / (14 - i); 
            series.addBar(time.plusDays(i), Duration.ofDays(1), simulatedPrice, simulatedPrice, simulatedPrice, simulatedPrice, 1000);
        }
        // Add today's data
        series.addBar(ZonedDateTime.now(), Duration.ofDays(1), currentPrice, currentPrice, currentPrice, currentPrice, 1000);

        ClosePriceIndicator closePrice = new ClosePriceIndicator(series);
        RSIIndicator rsi = new RSIIndicator(closePrice, 14);

        double currentRsi = rsi.getValue(series.getEndIndex()).doubleValue();
        
        return currentRsi < threshold; 
    }
}
