package pl.stockpulse.stock;

public class StockAlreadyExistsException extends RuntimeException {
    public StockAlreadyExistsException() {
        super("Stock with this symbol already exists");
    }
}