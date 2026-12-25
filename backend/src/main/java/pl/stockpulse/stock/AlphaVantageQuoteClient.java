package pl.stockpulse.stock;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class AlphaVantageQuoteClient implements StockQuoteClient {
    private final RestClient restClient;
    private final String apiKey;

    public AlphaVantageQuoteClient(@Value)

    @Override
    public BigDecimal fetchPrice(String symbol) {
        throw new QuoteException("Client is not implemented yet");
    }
}