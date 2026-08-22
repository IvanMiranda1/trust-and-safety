package trustAndSafety.application.vo;

import java.util.Objects;

public  final class WebhookEventId  {
    private final String value;

    private WebhookEventId(String value) {
        String normalized = Objects.requireNonNull(value, "WebhookEventId cannot be null")
                .trim();

        if (normalized.isBlank()) {
            throw new IllegalArgumentException(
                    "WebhookEventId cannot be blank");
        }

        this.value = normalized;
    }

    public static WebhookEventId of(String value) {
        return new WebhookEventId(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof WebhookEventId other)) {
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
