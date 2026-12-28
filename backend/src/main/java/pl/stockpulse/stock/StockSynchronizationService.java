package pl.stockpulse.stock;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class StockSynchronizationService {
    private final StockQuoteClient quoteClient;
    private final StockRepository stockRepository;

    public StockSynchronizationService(StockQuoteClient quoteClient, StockRepository stockRepository) {
        this.quoteClient = quoteClient;
        this.stockRepository = stockRepository;
    }

    public void synchronize(String symbol, String name, String currency) {
        BigDecimal price = quoteClient.fetchPrice(symbol);

        Stock stock = stockRepository.findBySymbol(symbol)
        .orElseGet(() -> new Stock(symbol, name, price, currency));

        stock.updateDetails(symbol, name, price, currency);
        stockRepository.saveAndFlush(stock);
    }
}