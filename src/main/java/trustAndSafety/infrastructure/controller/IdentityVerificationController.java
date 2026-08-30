package trustAndSafety.infrastructure.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import trustAndSafety.application.command.StartIdentityVerificationCommand;
import trustAndSafety.application.provider.StartIdentityVerificationResponse;
import trustAndSafety.application.useCase.ProcessDiditWebhookUseCase;
import trustAndSafety.application.useCase.StartIdentityVerificationUseCase;
import trustAndSafety.infrastructure.controller.dto.DiditWebhookRequestDto;
import trustAndSafety.infrastructure.controller.dto.StartIdentityVerificationRequestDto;
import trustAndSafety.infrastructure.controller.dto.StartIdentityVerificationResponseDto;
import trustAndSafety.infrastructure.controller.mapper.IdentityVerificationMapper;
import trustAndSafety.infrastructure.didit.mapper.DiditWebhookMapper;
import trustAndSafety.infrastructure.didit.security.DiditWebhookSignatureVerifier;

@RestController
@RequestMapping("/identity-verifications")
public class IdentityVerificationController {

    private final StartIdentityVerificationUseCase startIdentityVerificationUseCase;
    private final ProcessDiditWebhookUseCase processDiditWebhookUseCase;
    private final IdentityVerificationMapper mapper;
    private final DiditWebhookSignatureVerifier signatureVerifier;
    private final ObjectMapper objectMapper;
    private final DiditWebhookMapper diditWebhookMapper;

    public IdentityVerificationController(
            StartIdentityVerificationUseCase startIdentityVerificationUseCase,
            ProcessDiditWebhookUseCase processDiditWebhookUseCase,
            IdentityVerificationMapper mapper,
            DiditWebhookSignatureVerifier signatureVerifier,
            ObjectMapper objectMapper,
            DiditWebhookMapper diditWebhookMapper) {
        this.startIdentityVerificationUseCase = startIdentityVerificationUseCase;
        this.processDiditWebhookUseCase = processDiditWebhookUseCase;
        this.mapper = mapper;
        this.signatureVerifier = signatureVerifier;
        this.objectMapper = objectMapper;
        this.diditWebhookMapper = diditWebhookMapper;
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
            @RequestBody String rawBody,
            @RequestHeader("X-Timestamp") String timestamp,
            @RequestHeader("X-Signature") String signature)
            throws JsonProcessingException {

        signatureVerifier.verify(
                rawBody,
                timestamp,
                signature);

        DiditWebhookRequestDto request = objectMapper.readValue(
                rawBody,
                DiditWebhookRequestDto.class);

        diditWebhookMapper
                .toCommand(request)
                .ifPresent(
                        processDiditWebhookUseCase::execute);
        /**
         * In-memory implementation intended to provide atomic webhook acquisition
         * and duplicate protection within a single application instance.
         *
         * It does not provide durable storage or recovery for events that remain
         * in PROCESSING after an application or processing failure.
         */
    }

}