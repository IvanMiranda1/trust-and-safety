package trustAndSafety.infrastructure.controller.mapper;

import org.springframework.stereotype.Component;

import trustAndSafety.application.command.ProcessProviderVerificationResultCommand;
import trustAndSafety.application.command.StartIdentityVerificationCommand;
import trustAndSafety.application.provider.ProviderVerificationResult;
import trustAndSafety.application.provider.StartIdentityVerificationResponse;
import trustAndSafety.domain.vo.ParticipantId;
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
    
    //webhook

    
}
