package trustAndSafety.infrastructure.controller.mapper;

import org.springframework.stereotype.Component;

import trustAndSafety.application.command.ProcessProviderVerificationResultCommand;
import trustAndSafety.application.command.StartIdentityVerificationCommand;
import trustAndSafety.application.provider.StartIdentityVerificationResponse;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.infrastructure.controller.dto.DiditWebhookRequestDto;
import trustAndSafety.infrastructure.controller.dto.StartIdentityVerificationRequestDto;
import trustAndSafety.infrastructure.controller.dto.StartIdentityVerificationResponseDto;

@Component
public class IdentityVerificationMapper {

    public StartIdentityVerificationCommand toCommand(
            StartIdentityVerificationRequestDto request) {

        return new StartIdentityVerificationCommand(
                ParticipantId.of(request.participantId()));
    }

    public StartIdentityVerificationResponseDto toDto(
            StartIdentityVerificationResponse response) {

        return new StartIdentityVerificationResponseDto(
                response.verificationUrl().value());
    }

    // webhook
    // solo necesita el providerReference ya que luego el backend debe consulta el /decision de didits...
    public ProcessProviderVerificationResultCommand toCommand(
            DiditWebhookRequestDto dto) {

        return new ProcessProviderVerificationResultCommand(
                ProviderReference.of(dto.sessionId()));
    }

}
