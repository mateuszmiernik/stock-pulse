package pl.stockpulse.stock;

public class StockNotFoundException extends RuntimeException {

    public StockNotFoundException() {
        super("Stock not found");
    }
}