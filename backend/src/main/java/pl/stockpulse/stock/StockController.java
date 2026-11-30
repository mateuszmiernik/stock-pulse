package pl.stockpulse.stock;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stocks")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    public List<StockResponse> getAll() {
        return stockService.getAll();
    }

    @PostMapping
    public ResponseEntity<StockResponse> create(@Valid @RequestBody StockCreateRequest request) {
        StockResponse response = stockService.create(request);
        URI location = URI.create("/api/v1/stocks/" + response.id());
        return ResponseEntity.created(location).body(response);
    }
}