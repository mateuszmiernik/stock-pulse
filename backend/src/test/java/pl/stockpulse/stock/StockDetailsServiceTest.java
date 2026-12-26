package pl.stockpulse.stock;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StockDetailsServiceTest {

    private final StockRepository repository = mock(StockRepository.class);
    private final StockService service = new StockService(repository);

    @Test
    void getByIdReturnsFoundStock() {
        Stock stock = mock(Stock.class);
        when(repository.findById(42L)).thenReturn(Optional.of(stock));
        when(stock.getId()).thenReturn(42L);
        when(stock.getSymbol()).thenReturn("AAPL");

        StockResponse result = service.getById(42L);

        assertEquals(42L, result.id());
        assertEquals("AAPL", result.symbol());
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(StockNotFoundException.class, () -> service.getById(42L));
    }

    @Test
    void updateAllowsKeepingOwnSymbol() {
        Stock stock = mock(Stock.class);
        when(repository.findById(42L)).thenReturn(Optional.of(stock));
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.of(stock));
        when(stock.getId()).thenReturn(42L);
        when(repository.saveAndFlush(stock)).thenReturn(stock);

        service.update(42L, new StockCreateRequest(
                "aapl", "  Apple Inc.  ", new BigDecimal("12.50"), "usd"));

        verify(stock).updateDetails("AAPL", "Apple Inc.", new BigDecimal("12.50"), "USD");
        verify(repository).saveAndFlush(stock);
    }

    @Test
    void updateRejectsSymbolOfAnotherStock() {
        Stock target = mock(Stock.class);
        Stock other = mock(Stock.class);
        when(repository.findById(42L)).thenReturn(Optional.of(target));
        when(repository.findBySymbol("MSFT")).thenReturn(Optional.of(other));
        when(other.getId()).thenReturn(57L);

        assertThrows(StockAlreadyExistsException.class, () -> service.update(42L,
                new StockCreateRequest("MSFT", "Example", new BigDecimal("12.50"), "USD")));
        verify(repository, never()).saveAndFlush(target);
    }

    @Test
    void deleteUsesFoundStock() {
        Stock stock = mock(Stock.class);
        when(repository.findById(42L)).thenReturn(Optional.of(stock));

        service.delete(42L);

        verify(repository).delete(stock);
        verify(repository).flush();
    }

    @Test
    void deleteThrowsWhenMissing() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(StockNotFoundException.class, () -> service.delete(42L));
        verify(repository, never()).flush();
    }
}