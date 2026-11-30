package pl.stockpulse.stock;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StockServiceTest {

    private final StockRepository repository = mock(StockRepository.class);
    private final StockService service = new StockService(repository);

    @Test
    void normalizesAndReturnsSavedStock() {
        Stock saved = mock(Stock.class);
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.empty());
        when(repository.saveAndFlush(any(Stock.class))).thenReturn(saved);
        when(saved.getId()).thenReturn(42L);
        when(saved.getSymbol()).thenReturn("AAPL");
        when(saved.getName()).thenReturn("Apple Inc.");
        when(saved.getPrice()).thenReturn(new BigDecimal("180.2500"));
        when(saved.getCurrency()).thenReturn("USD");

        StockResponse response = service.create(new StockCreateRequest(
                "aapl", "  Apple Inc.  ", new BigDecimal("180.2500"), "usd"));

        assertEquals(42L, response.id());
        assertEquals("AAPL", response.symbol());
        verify(repository).saveAndFlush(org.mockito.ArgumentMatchers.argThat(stock ->
                stock.getSymbol().equals("AAPL")
                        && stock.getName().equals("Apple Inc.")
                        && stock.getCurrency().equals("USD")));
    }

    @Test
    void rejectsExistingSymbolBeforeSaving() {
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.of(mock(Stock.class)));

        assertThrows(StockAlreadyExistsException.class, () -> service.create(
                new StockCreateRequest("aapl", "Apple Inc.", new BigDecimal("1.00"), "USD")));
        verify(repository, never()).saveAndFlush(any(Stock.class));
    }

    @Test
    void translatesNamedOracleUniqueViolation() {
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.empty());
        SQLException oracleError = new SQLException("constraint UK_STOCKS_SYMBOL violated", "23000", 1);
        when(repository.saveAndFlush(any(Stock.class)))
                .thenThrow(new DataIntegrityViolationException("database error", oracleError));

        assertThrows(StockAlreadyExistsException.class, () -> service.create(
                new StockCreateRequest("AAPL", "Apple Inc.", new BigDecimal("1.00"), "USD")));
    }

    @Test
    void doesNotMislabelOtherIntegrityProblemsAsDuplicate() {
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.empty());
        DataIntegrityViolationException error = new DataIntegrityViolationException("other constraint");
        when(repository.saveAndFlush(any(Stock.class))).thenThrow(error);

        assertThrows(DataIntegrityViolationException.class, () -> service.create(
                new StockCreateRequest("AAPL", "Apple Inc.", new BigDecimal("1.00"), "USD")));
    }
}