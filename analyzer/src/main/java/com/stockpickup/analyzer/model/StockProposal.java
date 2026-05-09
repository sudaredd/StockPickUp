package com.stockpickup.analyzer.model;

public record StockProposal(
    String ticker,
    String action, // BUY, SELL, HOLD
    String reasoning,
    int confidenceScore
) {}
