# Deuda tecnica.
    implementar x-signature v2 para firmar el HMAC
⏳ Migrar a X-Signature-V2 (si Didit recomienda dejar la versión anterior).
Eventos
⏳ Decidir si IdentityVerification.submit() debe emitir IdentityVerificationSubmitted.
Modelo
⏳ Incorporar documentIssuingState (o el VO que definas) en el dominio si finalmente lo necesitás.
⏳ Agregar documentExpirationDate si Trekking lo va a consumir.
Documentos
⏳ Revisar si soportar nuevos DocumentType a medida que Didit agregue más.

Técnica
aplicar Idempotencia

---

# flujo de Trust & Safety

## nuevo flujo 3/08/2026

Agregados:
La segunda llamada a Didit (retrieveVerificationResult())
    El webhook no trae toda la información.
    El webhook sólo dispara el proceso.
    Después consultás la Decision API.
El modelo interno (ProviderVerificationResult)
    Este terminó siendo una muy buena decisión.
    El dominio nunca conoce DiditDecisionResponse.
    Toda la traducción ocurre antes de llegar al Aggregate.

---

StartIdentityVerificationUseCase
    ↓
IdentityVerificationProvider
    ↓
Didit

────────────────────────────────────

Didit Webhook
    ↓
HMAC Verification
    ↓
DiditWebhookMapper
    ↓
ProcessProviderVerificationResultUseCase
    ↓
IdentityVerificationProvider.retrieveVerificationResult()
    ↓
Didit Decision API
    ↓
DiditVerificationResultMapper
    ↓
ProviderVerificationResult
    ↓
IdentityVerification Aggregate
    ↓
Repository.save(...)
    ↓
Domain Events
    ↓
EventBus
    ↓
Handlers
        ├── CreateParticipantIdentity
        └── UpgradeParticipantTrust

---
