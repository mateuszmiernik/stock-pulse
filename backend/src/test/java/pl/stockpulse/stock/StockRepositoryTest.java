package pl.stockpulse.stock;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "stock.sync.enabled=false")
@Transactional
class StockRepositoryTest {

    @Autowired
    private StockRepository stockRepository;

    @Test
    void savesAndFindsStockBySymbol() {
        String symbol = "TEST" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Stock stock = new Stock(symbol, "Test company", new BigDecimal("180.2500"), "USD");

        Stock saved = stockRepository.saveAndFlush(stock);

        assertNotNull(saved.getId());
        Stock found = stockRepository.findBySymbol(symbol).orElseThrow();
        assertEquals(saved.getId(), found.getId());
        assertEquals(symbol, found.getSymbol());
        assertTrue(found.getPrice().compareTo(new BigDecimal("180.2500")) == 0);
    }
}