package pl.stockpulse.stock;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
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

    public StockResponse getById(Long id) {
        Stock stock = findStock(id);
        return StockResponse.from(stock);
    }

    @Transactional
    public StockResponse create(StockCreateRequest request) {
        String symbol = request.symbol().toUpperCase(Locale.ROOT);
        String currency = request.currency().toUpperCase(Locale.ROOT);
        String name = request.name().strip();

        if (stockRepository.findBySymbol(symbol).isPresent()) {
            throw new StockAlreadyExistsException();
        }

        Stock stock = new Stock(symbol, name, request.price(), currency);
        return saveStock(stock);
    }

    @Transactional
    public StockResponse update(Long id, StockCreateRequest request) {
        Stock stock = findStock(id);

        String symbol = request.symbol().toUpperCase(Locale.ROOT);
        String currency = request.currency().toUpperCase(Locale.ROOT);
        String name = request.name().strip();

        stockRepository.findBySymbol(symbol).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new StockAlreadyExistsException();
            }
        });

        stock.updateDetails(symbol, name, request.price(), currency);
        return saveStock(stock);
    }

    
    private Stock findStock(Long id) {
        return stockRepository.findById(id)
                .orElseThrow(StockNotFoundException::new);
    }

    private StockResponse saveStock(Stock stock) {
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

    @Transactional
    public void delete(Long id) {
        Stock stock = findStock(id);
        stockRepository.delete(stock);
        stockRepository.flush();
    }
}