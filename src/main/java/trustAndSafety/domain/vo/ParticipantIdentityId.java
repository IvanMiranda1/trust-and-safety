package trustAndSafety.domain.vo;

import java.util.Objects;

public final class ParticipantIdentityId {
    private final String value;

    private ParticipantIdentityId(String value) {
        String normalized = Objects.requireNonNull(value)
                .trim();

        if (normalized.isBlank()) {
            throw new IllegalArgumentException(
                    "ParticipantIdentityId cannot be null or blank");
        }

        this.value = normalized;
    }

    public static ParticipantIdentityId of(String value) {
        return new ParticipantIdentityId(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ParticipantIdentityId other)) {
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
