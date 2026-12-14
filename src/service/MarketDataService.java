
package service;

import model.MarketQuote;

import com.google.gson.*;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.Properties;

public class MarketDataService {

    private static final String API_URL =
            "https://www.piyasadoviz.com/api/v1/bankalar";

    private static final Set<String> TARGET_ASSETS =
            Set.of("USD", "EUR", "GBP", "XAU", "CEYREK");

    private final HttpClient client;
    private final String apiKey;

    // API anahtarını properties dosyasından oku
    public MarketDataService() {
        this(loadApiKey());
    }

    public MarketDataService(String apiKey) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("API key is missing.");
        }

        this.apiKey = apiKey;

        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    private static String loadApiKey() {

        Properties properties = new Properties();

        try (InputStream input =
                MarketDataService.class.getClassLoader()
                        .getResourceAsStream("market.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "market.properties not found."
                );
            }

            properties.load(input);

            String key = properties.getProperty(
                    "piyasadoviz.api-key"
            );

            if (key == null || key.isBlank()) {
                throw new IllegalStateException("API key is missing.");
            }

            return key.trim();

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Cannot read API configuration.", e
            );
        }
    }

    // API'den ham JSON verisini al
    public String fetchBankQuotes()
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(15))
                .header("X-API-Key", apiKey)
                .header("Accept", "application/json")
                .header("User-Agent", "CoreBankPro/1.0")
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "API error: HTTP " + response.statusCode()
            );
        }

        return response.body();
    }

    // JSON verisini MarketQuote nesnelerine dönüştür
    public List<MarketQuote> fetchMarketQuotes()
            throws IOException, InterruptedException {

        String json = fetchBankQuotes();

        return parseBankQuotes(json);
    }

    public List<MarketQuote> parseBankQuotes(String json) {

        JsonObject root = JsonParser.parseString(json)
                .getAsJsonObject();

        JsonArray banks = root.getAsJsonArray("veri");

        if (banks == null) {
            throw new IllegalArgumentException("Bank data not found.");
        }

        List<MarketQuote> quotes = new ArrayList<>();

        for (JsonElement bankElement : banks) {

            JsonObject bank = bankElement.getAsJsonObject();

            if (bank.has("okunamiyor")
                    && !bank.get("okunamiyor").isJsonNull()
                    && bank.get("okunamiyor").getAsBoolean()) {
                continue;
            }

            String bankCode = bank.get("kod").getAsString();
            String bankName = bank.get("ad").getAsString();

            JsonArray currencies = bank.getAsJsonArray("kurlar");

            if (currencies == null) {
                continue;
            }

            for (JsonElement currencyElement : currencies) {

                JsonObject currency = currencyElement.getAsJsonObject();

                String assetCode = currency.get("kod").getAsString();

                if (!TARGET_ASSETS.contains(assetCode)) {
                    continue;
                }

                try {

                    String assetName =
                            currency.get("ad").getAsString();

                    BigDecimal buyPrice = new BigDecimal(
                            currency.get("alis").getAsString()
                    );

                    BigDecimal sellPrice = new BigDecimal(
                            currency.get("satis").getAsString()
                    );

                    int unit = currency.get("birim").getAsInt();

                    OffsetDateTime updatedAt =
                            OffsetDateTime.parse(
                                    currency.get("degisti").getAsString()
                            );

                    MarketQuote quote = new MarketQuote(
                            bankCode,
                            bankName,
                            assetCode,
                            assetName,
                            buyPrice,
                            sellPrice,
                            unit,
                            updatedAt
                    );

                    quotes.add(quote);

                } catch (RuntimeException e) {

                    System.err.println(
                            "Invalid quote: "
                            + bankName + " - " + assetCode
                    );
                }
            }
        }

        return quotes;
    }
}
