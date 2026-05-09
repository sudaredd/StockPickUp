package com.stockpickup.common.model;

import java.math.BigDecimal;

public record StockSnapshot(
    String ticker,
    BigDecimal price,
    BigDecimal revenueGrowth,
    BigDecimal debtToEquity,
    BigDecimal capexGrowth,
    SectorContext sector
) {
}
