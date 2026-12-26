package pl.stockpulse.stock;

import java.math.BigDecimal;

public interface StockQuoteClient {
    BigDecimal fetchPrice(String symbol);
}