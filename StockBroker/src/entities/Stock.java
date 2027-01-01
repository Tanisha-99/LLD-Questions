package entities;

import enums.StockType;

import java.util.Objects;

import static validation.Validations.nonBlank;

public record Stock(String symbol, String name, StockType type) {
    public Stock {
        nonBlank("symbol", symbol);
        nonBlank("name", name);
        Objects.requireNonNull(type, "type is null");
    }
}
