package com.example.secure.lookup;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/**
 * Canonical lookup categories. Values are persisted in {@code lookup_values}
 * with {@code lookup_type} mapped to these enum constants.
 */
public enum LookupType {
    GENERICS(
        "generics",
        "Generics",
        "Generic names used across inventory and transfers."
    ),
    CATEGORIES(
        "categories",
        "Medicine categories",
        "Therapeutic / product categories for batch classification."
    ),
    SUPPLIERS(
        "suppliers",
        "Suppliers",
        "Vendor names used on purchases and batch intake."
    ),
    PAYMENT_METHODS(
        "payment-methods",
        "Payment methods",
        "Accepted tender types at the POS register."
    );

    private final String code;
    private final String label;
    private final String description;

    LookupType(String code, String label, String description) {
        this.code = code;
        this.label = label;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public static Optional<LookupType> fromCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        String normalized = code.trim().toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
            .filter(t -> t.code.equals(normalized) || t.name().equalsIgnoreCase(normalized.replace('-', '_')))
            .findFirst();
    }

    public static LookupType require(String codeOrName) {
        return fromCode(codeOrName)
            .or(() -> {
                try {
                    return Optional.of(LookupType.valueOf(codeOrName.trim().toUpperCase(Locale.ROOT).replace('-', '_')));
                } catch (Exception ex) {
                    return Optional.empty();
                }
            })
            .orElseThrow(() -> new IllegalArgumentException("Unknown lookup type: " + codeOrName));
    }
}
