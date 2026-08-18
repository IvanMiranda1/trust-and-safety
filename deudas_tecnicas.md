#DT-01 — Separar estado y vigencia de las evidencias

Actualmente ParticipantTrust utiliza EvidenceStatus para representar tanto el estado de obtención/verificación de una evidencia (NOT_PROVIDED, PENDING, VERIFIED, REJECTED) como situaciones relacionadas con su vigencia (EXPIRED, REQUIRES_RENEWAL).

Esto mezcla dos dimensiones conceptualmente diferentes:

Estado de la evidencia: si fue proporcionada, está pendiente, fue verificada o fue rechazada.
Vigencia de la evidencia: si una evidencia previamente válida expiró o requiere una nueva verificación por una política de negocio.

Se debe evaluar separar ambas dimensiones, posiblemente mediante:

dos enum independientes (EvidenceStatus + EvidenceValidity), o
un Value Object que encapsule ambas dimensiones y sus invariantes.

La solución definitiva debe garantizar que no puedan existir combinaciones inválidas, por ejemplo una evidencia REJECTED con una vigencia EXPIRED, si el dominio determina que dicha combinación carece de significado.

Decisión pendiente: definir las invariantes entre estado y vigencia y seleccionar la representación adecuada.

Prioridad: media/alta — resolver antes de considerar estable el modelo de ParticipantTrust.

*nota : no creamos un VO porque dos datos estén juntos; lo creamos cuando esa combinación representa un concepto con reglas que queremos encapsular.

---
DT-02 — Autenticidad del webhook

El procesamiento de webhooks externos debe estar condicionado a una firma válida (X-Signature, actualmente pendiente de migración a X-Signature v2).

Un webhook sin firma válida, con firma inválida o manipulado no debe ingresar al flujo de aplicación.

Objetivo: proteger la frontera entre infraestructura externa y dominio, evitando que una petición arbitraria pueda provocar cambios de estado como verifyIdentity().

Estado: HMAC implementado; migración a X-Signature v2 pendiente.

---

DT-03 — Idempotencia de CreateParticipantIdentity

IdentityVerificationApproved puede ser entregado más de una vez. CreateParticipantIdentityUseCase debe ser idempotente.

Antes de crear la identidad, debe comprobar si ya existe una ParticipantIdentity para el ParticipantId. Si ya existe, la operación debe finalizar sin crear un duplicado.

Objetivo: tolerar eventos duplicados sin producir múltiples identidades.

---

DT-04 — Unicidad de ParticipantIdentity

La unicidad de ParticipantIdentity por ParticipantId debe estar garantizada también en la capa de persistencia mediante una restricción única.

La comprobación realizada por el Use Case evita la mayoría de duplicados, pero no protege contra condiciones de carrera concurrentes.

Objetivo: garantizar la invariante incluso bajo ejecución concurrente.

Regla: un ParticipantId puede tener como máximo una ParticipantIdentity. 

---

DT-05 — Completar máquina de estados de IdentityVerification

Permitir decisiones finales (APPROVED / REJECTED) tanto desde SUBMITTED como desde IN_REVIEW.

Repetir IN_REVIEW mientras la verificación continúa en revisión debe ser tratado como operación idempotente/no-op, sin generar nuevos eventos ni producir error.

Agregar tests que cubran las transiciones y estados terminales.