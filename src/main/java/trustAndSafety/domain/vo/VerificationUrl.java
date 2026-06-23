package trustAndSafety.domain.vo;

import java.util.Objects;

public final class VerificationUrl {
    private final String value;
    
    private VerificationUrl(String value) {
        String normalized = Objects.requireNonNull(value)
                .trim();

        if (normalized.isBlank()) {
            throw new IllegalArgumentException(
                    "VerificationUrl cannot be null or blank");
        }

        this.value = normalized;
    }

    public static VerificationUrl of(String value) {
        return new VerificationUrl(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof VerificationUrl other)) {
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
