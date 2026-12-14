package model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;

public class MarketQuote {

    private final String bankCode;
    private final String bankName;
    private final String assetCode;
    private final String assetName;

    private final BigDecimal buyPrice;
    private final BigDecimal sellPrice;

    private final int unit;
    private final OffsetDateTime updatedAt;

    public MarketQuote(
            String bankCode,
            String bankName,
            String assetCode,
            String assetName,
            BigDecimal buyPrice,
            BigDecimal sellPrice,
            int unit,
            OffsetDateTime updatedAt) {

        this.bankCode = Objects.requireNonNull(bankCode);
        this.bankName = Objects.requireNonNull(bankName);
        this.assetCode = Objects.requireNonNull(assetCode);
        this.assetName = Objects.requireNonNull(assetName);
        this.buyPrice = Objects.requireNonNull(buyPrice);
        this.sellPrice = Objects.requireNonNull(sellPrice);
        this.unit = unit;
        this.updatedAt = Objects.requireNonNull(updatedAt);

        if (buyPrice.compareTo(BigDecimal.ZERO) < 0 ||
            sellPrice.compareTo(BigDecimal.ZERO) < 0 ||
            unit <= 0) {
            throw new IllegalArgumentException("Invalid market quote values.");
        }
    }

    public String getBankCode() {
        return bankCode;
    }

    public String getBankName() {
        return bankName;
    }

    public String getAssetCode() {
        return assetCode;
    }

    public String getAssetName() {
        return assetName;
    }

    public BigDecimal getBuyPrice() {
        return buyPrice;
    }

    public BigDecimal getSellPrice() {
        return sellPrice;
    }

    public int getUnit() {
        return unit;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
