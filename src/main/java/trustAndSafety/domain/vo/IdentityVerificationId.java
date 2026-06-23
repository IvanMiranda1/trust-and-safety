package trustAndSafety.domain.vo;

import java.util.Objects;

public final class IdentityVerificationId {
    private final String value;

    private IdentityVerificationId(String value) {
        String normalized = Objects.requireNonNull(value)
                .trim();

        if (normalized.isBlank()) {
            throw new IllegalArgumentException(
                    "IdentityVerificationId cannot be null or blank");
        }

        this.value = normalized;
    }

    public static IdentityVerificationId of(String value) {
        return new IdentityVerificationId(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof IdentityVerificationId other)) {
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