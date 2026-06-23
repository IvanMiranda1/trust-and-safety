package trustAndSafety.domain.vo;

import java.util.Objects;

public final class DocumentNumber {
    private final String value;

    private DocumentNumber(String value) {
        String normalized = Objects.requireNonNull(value)
                .trim();

        if (normalized.isBlank()) {
            throw new IllegalArgumentException(
                    "DocumentNumber cannot be null or blank");
        }

        this.value = normalized;
    }

    public static DocumentNumber of(String value) {

        return new DocumentNumber(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof DocumentNumber other)) {
            return false;
        }
        return value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }

}
