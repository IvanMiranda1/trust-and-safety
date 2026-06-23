package trustAndSafety.domain.vo;

import java.time.Instant;
import java.util.Objects;

public final class VerifiedAt {
    private final Instant value;

    private VerifiedAt(Instant value) {
        this.value = Objects.requireNonNull(value);
    }

    public static VerifiedAt of(Instant value) {
        return new VerifiedAt(value);
    }

    public Instant value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {

        if (this == o) {
            return true;
        }

        if (!(o instanceof VerifiedAt other)) {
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
        return value.toString();
    }
}
