package validation;

public record FieldComparison(
        String field,
        String sourceValue,
        String rule,
        String expectedValue,
        String cdpValue,
        boolean matched) {
}