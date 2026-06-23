package trustAndSafety.domain.vo;

import java.util.Objects;

public final class ParticipantId {
    private final String value;

    private ParticipantId(String value) {
        String normalized = Objects.requireNonNull(value)
                .trim();

        if (normalized.isBlank()) {
            throw new IllegalArgumentException(
                    "ParticipantId cannot be null or blank");
        }

        this.value = normalized;
    }

    public static ParticipantId of(String value) {
        return new ParticipantId(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ParticipantId other)) {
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
