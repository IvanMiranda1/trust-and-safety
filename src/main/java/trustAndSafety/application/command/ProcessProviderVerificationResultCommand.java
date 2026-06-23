package trustAndSafety.application.command;

import trustAndSafety.application.provider.ProviderVerificationResult;

public record ProcessProviderVerificationResultCommand(
    ProviderVerificationResult result
) {}
