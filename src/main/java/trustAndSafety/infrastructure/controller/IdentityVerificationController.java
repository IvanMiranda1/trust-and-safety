package trustAndSafety.infrastructure.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import trustAndSafety.application.command.StartIdentityVerificationCommand;
import trustAndSafety.application.provider.StartIdentityVerificationResponse;
import trustAndSafety.application.useCase.StartIdentityVerificationUseCase;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.infrastructure.controller.dto.StartIdentityVerificationRequestDto;
import trustAndSafety.infrastructure.controller.dto.StartIdentityVerificationResponseDto;

@RestController
@RequestMapping("/identity-verifications")
public class IdentityVerificationController {

    private final StartIdentityVerificationUseCase startIdentityVerificationUseCase;

    public IdentityVerificationController(
            StartIdentityVerificationUseCase startIdentityVerificationUseCase) {
        this.startIdentityVerificationUseCase = startIdentityVerificationUseCase;
    }

    @PostMapping
    public StartIdentityVerificationResponseDto startIdentityverification(
            @RequestBody StartIdentityVerificationRequestDto request) {

        ParticipantId participantId = 
            ParticipantId.of(request.participantId());

        StartIdentityVerificationCommand command = 
            new StartIdentityVerificationCommand(participantId);

        StartIdentityVerificationResponse response = 
            startIdentityVerificationUseCase.execute(command);

        StartIdentityVerificationResponseDto responseDto = new StartIdentityVerificationResponseDto(
                response.verificationUrl().value());

        return responseDto;

    }

}
/**
 * Recibir StartIdentityVerificationRequest.
 * Crear ParticipantId.
 * Crear StartIdentityVerificationCommand.
 * Ejecutar el StartIdentityVerificationUseCase.
 * Crear StartIdentityVerificationResponseDto.
 * Devolverlo.
 */