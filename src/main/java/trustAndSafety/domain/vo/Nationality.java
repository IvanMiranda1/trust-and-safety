package trustAndSafety.domain.vo;

import java.util.Objects;

public final class Nationality {
    private final String isoCode; // isoAlpha3 

    private Nationality(String isoCode) {
        String normalized = Objects.requireNonNull(isoCode).trim().toUpperCase();
        if (normalized.length() != 3) {
            throw new IllegalArgumentException(
                    "Nationality must be a valid ISO Alpha-3 code");
        }
        this.isoCode = normalized;
    }

    public static Nationality of(String isoAlpha3) {
        return new Nationality(isoAlpha3);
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
