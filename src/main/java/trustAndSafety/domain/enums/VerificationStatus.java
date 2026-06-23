package trustAndSafety.domain.enums;

public enum VerificationStatus {
    PENDING,
    SUBMITTED,
    IN_REVIEW,
    APPROVED,
    REJECTED,
    EXPIRED,
    REQUIRES_RENEWAL;

    public boolean isActive() {
        return this == PENDING
                || this == SUBMITTED
                || this == IN_REVIEW;
    }

    public boolean isFinal() {
        return this == APPROVED
                || this == REJECTED
                || this == EXPIRED;
    }

    public boolean canBeApproved() {
        return this == SUBMITTED
                || this == IN_REVIEW;
    }

    public boolean canBeRejected() {
        return this == SUBMITTED
                || this == IN_REVIEW;
    }
}
