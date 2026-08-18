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

# revision arquitectonica 

**1. Dominio**

* ¿`ParticipantTrust` tiene una responsabilidad clara?
* ¿`TrustLevel` realmente es estado derivado?
* ¿`EvidenceStatus` está bien definido?
* ¿Las transiciones pueden dejar estados inválidos?
* ¿Los nombres expresan correctamente el dominio?
* ¿Hay métodos que deberían desaparecer o cambiar?

**2. Encapsulamiento e invariantes**

* ¿Puede modificarse un estado sin recalcular `TrustLevel`?
* ¿Puede aparecer `PREMIUM` sin las cuatro evidencias?
* ¿Qué pasa con `updatedAt`?
* ¿Qué estados cuentan realmente como evidencia válida?

**3. Eventos**

* ¿Qué cambios deberían generar eventos?
* ¿Necesitamos eventos por evidencia o solamente por cambio de `TrustLevel`?
* ¿Qué consumidores necesitaría Trekking?

**4. Aplicación**

* Use cases.
* Repositories.
* Handlers.
* Cómo llegan las verificaciones a `ParticipantTrust`.
* Si hay responsabilidades que están mal ubicadas.

**5. Infraestructura**

* Persistencia.
* Mappers.
* Didit.
* Webhook.
* Qué queda acoplado al proveedor y qué no.

**6. SOLID / arquitectura**

* Dependencias.
* Separación de responsabilidades.
* Acoplamiento.
* Si algún componente está haciendo demasiado.
* Si estamos filtrando correctamente las reglas específicas de Trekking.


---