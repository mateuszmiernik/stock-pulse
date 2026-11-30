package pl.stockpulse.stock;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class StockService {

    private final StockRepository stockRepository;

    public StockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    public List<StockResponse> getAll() {
        return stockRepository.findAll().stream()
                .map(StockResponse::from)
                .toList();
    }

    public StockResponse create(StockCreateRequest request) {
        String symbol = request.symbol().toUpperCase(Locale.ROOT);
        String currency = request.currency().toUpperCase(Locale.ROOT);
        String name = request.name().strip();

        if (stockRepository.findBySymbol(symbol).isPresent()) {
            throw new StockAlreadyExistsException();
        }

        Stock stock = new Stock(symbol, name, request.price(), currency);
        try {
            return StockResponse.from(stockRepository.saveAndFlush(stock));
        } catch (DataIntegrityViolationException exception) {
            if (isSymbolUniqueViolation(exception)) {
                throw new StockAlreadyExistsException();
            }
            throw exception;
        }
    }

    private boolean isSymbolUniqueViolation(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException
                    && sqlException.getErrorCode() == 1
                    && sqlException.getMessage() != null
                    && sqlException.getMessage().toUpperCase(Locale.ROOT).contains("UK_STOCKS_SYMBOL")) {
                return true;
            }
        }
        return false;
    }
}