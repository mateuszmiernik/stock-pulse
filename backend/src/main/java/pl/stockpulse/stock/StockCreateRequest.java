package pl.stockpulse.stock;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record StockCreateRequest(
        @NotBlank
        @Pattern(regexp = "[A-Za-z0-9][A-Za-z0-9.\\-]{0,19}")
        String symbol,

        @NotBlank
        @Size(max = 255)
        String name,

        @NotNull
        @DecimalMin("0.0")
        @Digits(integer = 15, fraction = 4)
        BigDecimal price,

        @NotBlank
        @Pattern(regexp = "[A-Za-z]{3}")
        String currency
) {
}