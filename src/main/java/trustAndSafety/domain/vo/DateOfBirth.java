package trustAndSafety.domain.vo;

import java.time.LocalDate;
import java.util.Objects;

public final class DateOfBirth {
    private final LocalDate value;

    private DateOfBirth(LocalDate value) {

        LocalDate normalized = Objects.requireNonNull(value);

        if (normalized.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "DateOfBirth cannot be in the future");
        }

        this.value = normalized;
    }

    public static DateOfBirth of(LocalDate value) {
        return new DateOfBirth(value);
    }

    public LocalDate value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {

        if (this == o) {
            return true;
        }

        if (!(o instanceof DateOfBirth other)) {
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
