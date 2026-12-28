package pl.stockpulse.stock;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StockSynchronizationServiceTest {

    private final StockQuoteClient client = mock(StockQuoteClient.class);
    private final StockRepository repository = mock(StockRepository.class);
    private final StockSynchronizationService service =
            new StockSynchronizationService(client, repository);

    @Test
    void createsStockWhenSymbolIsMissing() {
        when(client.fetchPrice("AAPL")).thenReturn(new BigDecimal("180.2500"));
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.empty());

        service.synchronize("AAPL", "Apple Inc.", "USD");

        verify(repository).saveAndFlush(argThat(stock ->
                stock.getSymbol().equals("AAPL")
                        && stock.getName().equals("Apple Inc.")
                        && stock.getCurrency().equals("USD")
                        && stock.getPrice().compareTo(new BigDecimal("180.2500")) == 0));
    }

    @Test
    void updatesExistingStock() {
        Stock existing = new Stock("AAPL", "Old name", new BigDecimal("1.0000"), "USD");
        when(client.fetchPrice("AAPL")).thenReturn(new BigDecimal("180.2500"));
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.of(existing));

        service.synchronize("AAPL", "Apple Inc.", "USD");

        assertEquals("Apple Inc.", existing.getName());
        assertEquals(new BigDecimal("180.2500"), existing.getPrice());
        verify(repository).saveAndFlush(existing);
    }

    @Test
    void doesNotSaveWhenProviderFails() {
        when(client.fetchPrice("AAPL")).thenThrow(new QuoteException("Unavailable"));

        assertThrows(QuoteException.class,
                () -> service.synchronize("AAPL", "Apple Inc.", "USD"));
        verify(repository, never()).findBySymbol("AAPL");
        verify(repository, never()).saveAndFlush(any(Stock.class));
    }
}