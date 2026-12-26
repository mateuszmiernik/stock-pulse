package pl.stockpulse.stock;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AlphaVantageQuoteClient implements StockQuoteClient {
    private final RestClient restClient;
    private final String apiKey;

    public AlphaVantageQuoteClient(@Value("${ALPHA_VANTAGE_API_KEY:}") String apiKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(5000);
        factory.setReadTimeout(5000);
        this.restClient = RestClient.builder()
            .requestFactory(factory)
            .build();
        this.apiKey = apiKey;
    }

    @Override
    public BigDecimal fetchPrice(String symbol) {
        if(apiKey.isBlank() || apiKey.equals("replace_with_api_key")){
            throw new QuoteException("Provider key is not configured");
        }

        Map<?, ?> response = restClient.get()
            .uri(builder -> builder
                    .scheme("https")
                    .host("www.alphavantage.co")
                    .path("/query")
                    .queryParam("function", "GLOBAL_QUOTE")
                    .queryParam("symbol", symbol)
                    .queryParam("apikey", apiKey)
                    .build())
            .retrieve()
            .body(Map.class);

         return parsePrice(response, symbol);
    }


    static BigDecimal parsePrice(Map<?, ?> response, String expectedSymbol) {
            if (response == null) {
                throw new QuoteException("Provider returned an empty response");
            }
            if (response.containsKey("Note") || response.containsKey("Information")) {
                throw new QuoteException("Provider returned a limit or information message");
            }
            if (!(response.get("Global Quote") instanceof Map<?, ?> quote)) {
                throw new QuoteException("Provider response has no quote");
            }
            if (!(quote.get("01. symbol") instanceof String actualSymbol)
                    || !expectedSymbol.equalsIgnoreCase(actualSymbol)) {
                throw new QuoteException("Provider returned an unexpected symbol");
            }
            if (!(quote.get("05. price") instanceof String priceText)
                    || !priceText.matches("[0-9]+(\\.[0-9]+)?")) {
                throw new QuoteException("Provider returned an invalid price");
            }

            try {
                BigDecimal price = new BigDecimal(priceText).setScale(4, RoundingMode.UNNECESSARY);
                if (price.precision() > 19) {
                    throw new QuoteException("Provider price exceeds database precision");
                }
                return price;
            } catch (ArithmeticException exception) {
                throw new QuoteException("Provider price has too many decimal places");
            }
    }
}