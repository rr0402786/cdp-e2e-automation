package validation;

public record FieldComparison(
        String field,
        String sourceValue,
        String cdpValue,
        boolean matched) {
}
