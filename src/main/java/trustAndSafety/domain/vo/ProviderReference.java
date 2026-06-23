package trustAndSafety.domain.vo;

import java.util.Objects;

public final class ProviderReference {
    private final String value;

    private ProviderReference(String value) {
        String normalized = Objects.requireNonNull(value)
                .trim();

        if (normalized.isBlank()) {
            throw new IllegalArgumentException(
                    "ProviderReference cannot be null or blank");
        }

        this.value = normalized;
    }

    public static ProviderReference of(String value) {
        return new ProviderReference(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ProviderReference other)) {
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
