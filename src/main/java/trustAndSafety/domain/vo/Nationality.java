package trustAndSafety.domain.vo;

import java.util.Objects;

public final class Nationality {
    private final String isoCode; // isoAlpha2

    private Nationality(String isoCode) {
        String normalized = Objects.requireNonNull(isoCode).trim().toUpperCase();
        if (normalized.length() != 2) {
            throw new IllegalArgumentException(
                    "Nationality must be a valid ISO Alpha-2 code");
        }
        this.isoCode = normalized;
    }

    public static Nationality of(String isoAlpha2) {
        return new Nationality(isoAlpha2);
    }

    public String value() {
        return isoCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Nationality other)) {
            return false;
        }
        return isoCode.equals(other.isoCode);
    }

    @Override
    public int hashCode() {
        return isoCode.hashCode();
    }

    @Override
    public String toString() {
        return isoCode;
    }
}
