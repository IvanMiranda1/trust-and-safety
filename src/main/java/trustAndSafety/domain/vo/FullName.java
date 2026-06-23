package trustAndSafety.domain.vo;

import java.util.Objects;

public final class FullName {

    private final String firstName;

    private final String lastName;

    private FullName(
            String firstName,
            String lastName) {

        this.firstName = normalize(
                firstName,
                "FirstName");

        this.lastName = normalize(
                lastName,
                "LastName");
    }

    public static FullName of(
            String firstName,
            String lastName) {

        return new FullName(
                firstName,
                lastName);
    }

    public String firstName() {
        return firstName;
    }

    public String lastName() {
        return lastName;
    }

    public String value() {
        return firstName + " " + lastName;
    }

    @Override
    public boolean equals(Object o) {

        if (this == o) {
            return true;
        }

        if (!(o instanceof FullName other)) {
            return false;
        }

        return firstName.equals(other.firstName)
                && lastName.equals(other.lastName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                firstName,
                lastName);
    }

    @Override
    public String toString() {
        return value();
    }

    private static String normalize(
            String value,
            String fieldName) {

        String normalized = Objects.requireNonNull(value)
                .trim();

        if (normalized.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be null or blank");
        }

        return normalized;
    }
}