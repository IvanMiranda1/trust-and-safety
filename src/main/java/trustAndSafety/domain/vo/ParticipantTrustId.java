package trustAndSafety.domain.vo;

import java.util.Objects;

public final class ParticipantTrustId {
    private final String value;

    private ParticipantTrustId(String value) {
        String normalized = Objects.requireNonNull(value)
                .trim();

        if (normalized.isBlank()) {
            throw new IllegalArgumentException(
                    "ParticipantTrustId cannot be null or blank");
        }

        this.value = normalized;
    }

    public static ParticipantTrustId of(String value) {
        return new ParticipantTrustId(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ParticipantTrustId other)) {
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
