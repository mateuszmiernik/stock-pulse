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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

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

    @GetMapping("/{id}")
    public StockResponse getById(@PathVariable("id") Long id) {
        return stockService.getById(id);
    }

    @PutMapping("/{id}")
    public StockResponse update(
        @PathVariable("id") Long id,
        @Valid @RequestBody StockCreateRequest request) {
            return stockService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        stockService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<StockResponse> create(@Valid @RequestBody StockCreateRequest request) {
        StockResponse response = stockService.create(request);
        URI location = URI.create("/api/v1/stocks/" + response.id());
        return ResponseEntity.created(location).body(response);
    }
}