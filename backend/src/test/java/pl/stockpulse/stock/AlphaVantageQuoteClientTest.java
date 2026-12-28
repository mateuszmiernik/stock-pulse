package pl.stockpulse.stock;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AlphaVantageQuoteClientTest {

    @Test
    void readsValidPrice() {
        Map<String, Object> response = Map.of("Global Quote", Map.of(
                "01. symbol", "AAPL",
                "05. price", "180.2500"));

        assertEquals(new BigDecimal("180.2500"),
                AlphaVantageQuoteClient.parsePrice(response, "AAPL"));
    }

    @Test
    void rejectsProviderInformation() {
        Map<String, Object> response = Map.of("Information", "Limit reached");
        assertThrows(QuoteException.class,
                () -> AlphaVantageQuoteClient.parsePrice(response, "AAPL"));
    }

    @Test
    void rejectsWrongSymbol() {
        Map<String, Object> response = Map.of("Global Quote", Map.of(
                "01. symbol", "MSFT",
                "05. price", "180.2500"));
        assertThrows(QuoteException.class,
                () -> AlphaVantageQuoteClient.parsePrice(response, "AAPL"));
    }

    @Test
    void rejectsPriceThatNeedsRounding() {
        Map<String, Object> response = Map.of("Global Quote", Map.of(
                "01. symbol", "AAPL",
                "05. price", "1.12345"));
        assertThrows(QuoteException.class,
                () -> AlphaVantageQuoteClient.parsePrice(response, "AAPL"));
    }
}