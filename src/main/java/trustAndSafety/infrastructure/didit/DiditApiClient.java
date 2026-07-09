package trustAndSafety.infrastructure.didit;


import trustAndSafety.infrastructure.didit.dto.DiditDecisionResponse;
import trustAndSafety.infrastructure.didit.dto.DiditStartVerificationRequest;
import trustAndSafety.infrastructure.didit.dto.DiditStartVerificationResponse;
//Puerto para comunicarse con la api de didit
public interface DiditApiClient {
    
    DiditStartVerificationResponse startVerification(
        DiditStartVerificationRequest request
    );

    DiditDecisionResponse retrieveDecision(
        String sessionId);
}
