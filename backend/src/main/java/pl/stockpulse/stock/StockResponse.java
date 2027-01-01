package pl.stockpulse.stock;

import java.math.BigDecimal;

public record StockResponse(
        Long id,
        String symbol,
        String name,
        BigDecimal price,
        String currency) {
    public static StockResponse from(Stock stock) {
        return new StockResponse(
                stock.getId(),
                stock.getSymbol(),
                stock.getName(),
                stock.getPrice(),
                stock.getCurrency()
        );
    }
}