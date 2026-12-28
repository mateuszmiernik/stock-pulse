package pl.stockpulse.stock;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "stock.sync.enabled", havingValue = "true", matchIfMissing = true)

public class StockSyncRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(StockSyncRunner.class);
    
    private final StockSynchronizationService synchronizationService;
    private final String apiKey;

    public StockSyncRunner(StockSynchronizationService synchronizationService, @Value("${ALPHA_VANTAGE_API_KEY:}") String apiKey) {
        this.synchronizationService = synchronizationService;
        this.apiKey = apiKey;
    }

    @Override
    public void run(ApplicationArguments args) {
        if(apiKey.isBlank() || apiKey.equals("replace_with_api_key")) {
            log.warn("Stock synchronization skipped: provider key is not configured");
            return;
        }

        List<TrackedStock> stocks = List.of(
            new TrackedStock("AAPL", "Apple Inc.", "USD"),
            new TrackedStock("MSFT", "Microsoft Corporation", "USD"),
            new TrackedStock("IBM", "International Business Machines Corporation", "USD")
        );

        for (TrackedStock stock : stocks) {
            try {
                synchronizationService.synchronize(stock.symbol(), stock.name(), stock.currency());
                log.info("Stock synchronization succeeded for {}", stock.symbol());
            } catch (RuntimeException exception) {
                log.warn("Stock synchronization failed for {}; existing data was not deliberately deleted", stock.symbol());
            }
        }


    }

    private record TrackedStock(String symbol, String name, String currency) {}
}