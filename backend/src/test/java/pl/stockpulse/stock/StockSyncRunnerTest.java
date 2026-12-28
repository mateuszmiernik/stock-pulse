package pl.stockpulse.stock;

import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class StockSyncRunnerTest {

    @Test
    void skipsWhenKeyIsMissing() {
        StockSynchronizationService service = mock(StockSynchronizationService.class);
        StockSyncRunner runner = new StockSyncRunner(service, "");

        runner.run(null);

        verify(service, never()).synchronize(anyString(), anyString(), anyString());
    }

    @Test
    void continuesAfterOneSymbolFails() {
        StockSynchronizationService service = mock(StockSynchronizationService.class);
        doThrow(new QuoteException("Unavailable"))
                .when(service).synchronize("AAPL", "Apple Inc.", "USD");
        StockSyncRunner runner = new StockSyncRunner(service, "test-key-not-real");

        runner.run(null);

        verify(service).synchronize("AAPL", "Apple Inc.", "USD");
        verify(service).synchronize("MSFT", "Microsoft Corporation", "USD");
        verify(service).synchronize("IBM", "International Business Machines Corporation", "USD");
    }
}