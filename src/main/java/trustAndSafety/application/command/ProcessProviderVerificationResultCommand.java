package trustAndSafety.application.command;


import trustAndSafety.domain.vo.ProviderReference;

public record ProcessProviderVerificationResultCommand(
    ProviderReference providerReference
) {}
