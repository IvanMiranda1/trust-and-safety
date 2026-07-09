package trustAndSafety.infrastructure.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import trustAndSafety.application.command.ProcessProviderVerificationResultCommand;
import trustAndSafety.application.command.StartIdentityVerificationCommand;
import trustAndSafety.application.provider.StartIdentityVerificationResponse;
import trustAndSafety.application.useCase.ProcessProviderVerificationResultUseCase;
import trustAndSafety.application.useCase.StartIdentityVerificationUseCase;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.infrastructure.controller.dto.DiditWebhookRequestDto;
import trustAndSafety.infrastructure.controller.dto.StartIdentityVerificationRequestDto;
import trustAndSafety.infrastructure.controller.dto.StartIdentityVerificationResponseDto;
import trustAndSafety.infrastructure.controller.mapper.IdentityVerificationMapper;

@RestController
@RequestMapping("/identity-verifications")
public class IdentityVerificationController {

    private final StartIdentityVerificationUseCase startIdentityVerificationUseCase;
    private final ProcessProviderVerificationResultUseCase processProviderVerificationResultUseCase;
    private final IdentityVerificationMapper mapper;

    public IdentityVerificationController(
            StartIdentityVerificationUseCase startIdentityVerificationUseCase,
            ProcessProviderVerificationResultUseCase processProviderVerificationResultUseCase,
            IdentityVerificationMapper mapper) {
        this.startIdentityVerificationUseCase = startIdentityVerificationUseCase;
        this.processProviderVerificationResultUseCase = processProviderVerificationResultUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    public StartIdentityVerificationResponseDto startIdentityVerification(
            @RequestBody StartIdentityVerificationRequestDto request) {

        StartIdentityVerificationCommand command = mapper.toCommand(request);

        StartIdentityVerificationResponse response = startIdentityVerificationUseCase.execute(command);

        return mapper.toDto(response);

    }

    @PostMapping("/webhook")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void webhook(
            @RequestBody DiditWebhookRequestDto request) {
        if (!request.status().equals("Approved")
                && !request.status().equals("Declined")) {
            return;
        }
        ProcessProviderVerificationResultCommand command = new ProcessProviderVerificationResultCommand(
                ProviderReference.of(request.sessionId()));

        processProviderVerificationResultUseCase.execute(command);
    }

}