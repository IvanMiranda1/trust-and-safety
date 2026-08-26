# Trust & Safety — Identity Verification

This module is responsible for managing identity verification and trust-related
capabilities.

Its primary responsibility is to coordinate identity verification workflows
without coupling the domain model to a specific external identity provider.

The module currently focuses on the lifecycle of an identity verification:

```text
PENDING
   │
   │ submit verification
   ▼
SUBMITTED
   │
   ├──────────────► IN_REVIEW
   │                    │
   │                    ├──────────► APPROVED
   │                    │
   │                    └──────────► REJECTED
   │
   ├───────────────────► APPROVED
   │
   └───────────────────► REJECTED


APPROVED
   │
   ├──────────────► REQUIRES_RENEWAL
   │
   └──────────────► EXPIRED
```

## Goals

The main goals of this module are:

- Keep identity verification independent from external providers.
- Protect the domain from provider-specific concepts.
- Support asynchronous verification workflows.
- Handle webhook retries and duplicate deliveries.
- Maintain explicit lifecycle transitions and invariants.
- Publish domain events when meaningful state changes occur.
- Allow external providers to be replaced without changing domain logic.

## Architecture

The module follows a Ports and Adapters / Hexagonal Architecture approach.

```text
                    External World
                          │
                          ▼
                 ┌──────────────────┐
                 │  Infrastructure  │
                 │                  │
                 │ Controllers      │
                 │ Webhooks         │
                 │ Provider Adapters│
                 └────────┬─────────┘
                          │
                          ▼
                 ┌──────────────────┐
                 │   Application    │
                 │                  │
                 │ Use Cases        │
                 │ Commands         │
                 │ Ports            │
                 └────────┬─────────┘
                          │
                          ▼
                 ┌──────────────────┐
                 │      Domain      │
                 │                  │
                 │ Aggregates       │
                 │ Value Objects    │
                 │ Domain Events    │
                 │ Invariants       │
                 └──────────────────┘
```

Dependencies point toward the domain.

The domain does not depend on:

- Spring
- HTTP
- JSON
- Didit
- a database implementation
- webhook infrastructure

## Identity Verification Lifecycle

The central aggregate is:

```
IdentityVerification
```

It is responsible for protecting the invariants of the verification lifecycle.

Possible states include:

- `PENDING`
- `SUBMITTED`
- `IN_REVIEW`
- `APPROVED`
- `REJECTED`
- `REQUIRES_RENEWAL`
- `EXPIRED`

State transitions are performed through explicit aggregate methods rather than
allowing external layers to directly modify the status.

Examples:

```
submit(...)
approve(...)
reject(...)
markInReview(...)
requireRenewal()
expire()
```

This prevents application or infrastructure code from performing arbitrary
state changes.

For example:

```text
Application
     │
     │ "approve this verification"
     ▼
IdentityVerification.approve(...)
     │
     ├── validates current state
     │
     ├── applies transition
     │
     ├── updates timestamps
     │
     └── registers domain event
```

## Aggregate Invariants

The aggregate explicitly controls valid transitions.

For example:

```text
SUBMITTED
    │
    ├── APPROVED
    │
    ├── REJECTED
    │
    └── IN_REVIEW
```

A verification cannot be arbitrarily approved from an invalid state.

The aggregate validates the current state before applying transitions.

Conceptually:

```java
ensureStatus(
    SUBMITTED,
    IN_REVIEW
);
```

This keeps lifecycle rules inside the domain instead of spreading them across
controllers or use cases.

## Idempotent State Transitions

External systems may retry operations or deliver events more than once.

For that reason, relevant aggregate transitions are idempotent.

Example:

```text
APPROVED result
       │
       ▼
verification.approve()
       │
       ▼
APPROVED
```

If the same result is processed again:

```text
APPROVED result
       │
       ▼
verification.approve()
       │
       ▼
no-op
```

The aggregate does not register another domain event.

This provides a second layer of protection in addition to webhook idempotency.

## External Identity Providers

The domain does not know about a specific identity verification provider.

Instead, Application depends on a port:

```java
public interface IdentityVerificationProvider {

    ProviderVerificationSession startVerification(
            ParticipantId participantId);

    ProviderVerificationResult retrieveVerificationResult(
            ProviderReference providerReference);
}
```

The application expresses what it needs:

- Start a verification
- Retrieve a verification result

Infrastructure provides the implementation.

Example:

```text
Application
      │
      ▼
IdentityVerificationProvider
      │
      ├──────────────► Didit Adapter
      │
      ├──────────────► Another Provider Adapter
      │
      └──────────────► Fake Provider
```

This allows providers to change without modifying the domain model.

## Provider Result Translation

External provider data is translated into an internal representation:

```
ProviderVerificationResult
```

The application works with internal concepts such as:

- `ProviderVerificationStatus`
- `ProviderReference`
- `FullName`
- `DateOfBirth`
- `Nationality`
- `DocumentType`
- `DocumentNumber`
- `RejectionReason`

Provider-specific response models should not leak into the domain.

The adapter is responsible for translating:

```text
External Provider Response
            │
            ▼
ProviderVerificationResult
```

## Asynchronous Verification Flow

Identity verification is asynchronous.

Starting a verification does not immediately mean that the identity is approved.

The flow is:

```text
Client
   │
   ▼
Start Identity Verification
   │
   ▼
External Provider
   │
   ▼
Verification Session
   │
   │
   │ user completes verification
   │
   ▼
Provider Webhook
```

The webhook notifies the application that the verification may have changed.

## Webhook Processing

The webhook flow is intentionally separated into several responsibilities.

```text
External Provider
       │
       ▼
IdentityVerificationController
       │
       ├── Verify signature
       │
       ├── Deserialize JSON
       │
       ▼
DiditWebhookMapper
       │
       ├── Filter relevant webhook types
       │
       ├── Filter relevant statuses
       │
       ▼
ProcessDiditWebhookUseCase
       │
       ├── Webhook idempotency
       │
       ▼
ProcessProviderVerificationResultUseCase
       │
       ├── Retrieve provider result
       │
       ├── Load aggregate
       │
       ├── Apply domain transition
       │
       ├── Persist aggregate
       │
       └── Publish domain events
```

## Webhook Signature Verification

Webhook requests are authenticated before they are processed.

The controller receives:

- Raw Body
- Timestamp
- Signature

The raw request body is verified before deserialization and processing.

Conceptually:

```text
raw body
    │
    ▼
signature verification
    │
    ├── invalid → reject request
    │
    ▼
deserialize JSON
    │
    ▼
continue processing
```

This prevents untrusted requests from reaching application logic.

## Webhook Mapping and Filtering

The external provider may send different webhook types.

Not every webhook represents an event that should trigger verification result
processing.

The mapper acts as an anti-corruption boundary.

```text
DiditWebhookRequestDto
          │
          ▼
DiditWebhookMapper
          │
          ├── relevant webhook?
          │
          ├── relevant status?
          │
          ▼
ProcessDiditWebhookCommand
```

Irrelevant webhooks are ignored.

This prevents provider-specific event semantics from leaking into application
use cases.

The DTO represents what the provider sends.

The command represents what the application needs.

```
DTO ≠ Command
```

## Why Webhook Status Is Not the Source of Truth

A webhook indicates that something happened.

The application does not directly trust the webhook payload as the final source
of truth for the verification decision.

Instead:

```text
Webhook
    │
    │ identifies provider session
    ▼
ProcessDiditWebhookUseCase
    │
    ▼
IdentityVerificationProvider
    │
    ▼
Retrieve verification result
    │
    ▼
ProviderVerificationResult
```

This separates notification from authoritative state retrieval.

The webhook acts primarily as a trigger.

The provider result determines the domain transition.

## Webhook Idempotency

Webhook providers may retry the same event.

Duplicate deliveries must not cause duplicate processing.

For that reason, webhook processing uses:

```
WebhookEventId
```

and the following port:

```
WebhookInbox
```

Conceptually:

```java
boolean acquired =
        webhookInbox.tryAcquire(eventId);
```

The semantics are:

```text
First delivery
      │
      ▼
tryAcquire(eventId)
      │
      ▼
true
      │
      ▼
process webhook
```

A duplicate delivery:

```text
Same eventId
      │
      ▼
tryAcquire(eventId)
      │
      ▼
false
      │
      ▼
ignore
```

## Concurrent Webhook Processing

Duplicate webhooks may arrive concurrently.

The in-memory implementation guarantees exclusive acquisition.

Conceptually:

```text
Thread A                     Thread B

tryAcquire(event-1)          tryAcquire(event-1)

       │                            │
       ▼                            ▼

     true                        false
```

Exactly one execution obtains ownership of the event.

The important invariant is:

```
Two concurrent attempts
for the same event

Exactly one succeeds
```

The implementation detail may change.

For example:

```text
InMemoryWebhookInbox
        ↓
Database-backed WebhookInbox
        ↓
Distributed implementation
```

The application depends only on the `WebhookInbox` contract.

## Webhook Processing Flow

The orchestration is performed by:

```
ProcessDiditWebhookUseCase
```

Conceptually:

```text
tryAcquire(eventId)
        │
        ├── false
        │      │
        │      └── stop
        │
        └── true
               │
               ▼
      ProcessProviderVerificationResultUseCase
               │
               ▼
      markAsProcessed(eventId)
```

An event is marked as processed only after the processing operation completes
successfully.

## Processing a Provider Result

`ProcessProviderVerificationResultUseCase` coordinates the transition from an
external provider result to domain behavior.

Conceptually:

```text
ProviderReference
       │
       ▼
IdentityVerificationProvider
       │
       ▼
ProviderVerificationResult
       │
       ▼
IdentityVerificationRepository
       │
       ▼
IdentityVerification Aggregate
```

Depending on the provider result:

```text
APPROVED
    │
    ▼
verification.approve(...)


REJECTED
    │
    ▼
verification.reject(...)


IN_REVIEW
    │
    ▼
verification.markInReview(...)


EXPIRED
    │
    ▼
currently no direct transition
```

After a meaningful state change:

```text
Aggregate
    │
    ├── Repository.save()
    │
    └── EventBus.publish(
            pullDomainEvents()
       )
```

## Domain Events

The aggregate publishes domain events when meaningful state transitions occur.

Examples:

- `IdentityVerificationSubmitted`
- `IdentityVerificationApproved`
- `IdentityVerificationRejected`
- `IdentityVerificationSentToReview`
- `IdentityVerificationRenewalRequired`
- `IdentityVerificationExpired`

Events allow other parts of the system to react without making the
`IdentityVerification` aggregate directly depend on them.

Conceptually:

```text
IdentityVerification
        │
        ▼
IdentityVerificationApproved
        │
        ├────────► Identity Management
        │
        ├────────► Trust Management
        │
        ├────────► Notifications
        │
        └────────► Other subscribers
```

The aggregate does not know who consumes its events.

This follows the Dependency Inversion Principle.

## Event Collection

Aggregates inherit event handling behavior from:

```
AggregateRoot
```

Events are registered internally:

```java
registerEvent(event);
```

When the application layer completes the operation:

```java
verification.pullDomainEvents();
```

The method:

- Returns the currently registered events.
- Clears the internal event collection.

This prevents the same domain event from being published repeatedly during
subsequent operations.

## Testing Strategy

The module uses unit tests to validate behavior rather than implementation
details.

Tests cover:

- **Aggregate behavior**
  - Valid state transitions
  - Invalid state transitions
  - Domain invariants
  - Idempotent transitions
  - Domain event registration
- **Provider result processing**
  - `APPROVED`
  - `REJECTED`
  - `IN_REVIEW`
  - `EXPIRED`
  - Repeated provider results
- **Webhook idempotency**
  - Already processed events
  - Exclusive acquisition
  - Concurrent attempts
- **Webhook mapping**
  - Supported webhook types
  - Unsupported webhook types
  - Processable statuses
  - Non-processable statuses
  - DTO → Command translation
- **Controller behavior**
  - Valid signatures
  - Invalid signatures
  - JSON deserialization
  - Webhook mapping
  - Use case execution

Tests should describe observable behavior.

For example:

```
Exactly one concurrent acquisition succeeds
```

is preferred over testing:

```
ConcurrentHashMap.putIfAbsent()
```

The implementation can change while the behavioral contract remains stable.

## Important Design Decisions

### 1. The domain does not depend on the identity provider

External provider APIs are isolated behind:

```
IdentityVerificationProvider
```

This prevents provider-specific models from leaking into the domain.

### 2. Webhooks are triggers, not the source of truth

Webhook payloads indicate that a verification should be checked.

The application retrieves the provider result before applying domain changes.

### 3. Idempotency exists at multiple levels

The system protects against duplicate processing through:

```
Webhook Inbox
        +
Aggregate idempotent transitions
```

The webhook layer protects the entry point.

The aggregate protects domain state transitions.

### 4. Aggregate lifecycle rules belong in the domain

The application coordinates operations.

The aggregate decides whether a transition is valid.

```text
Application
    │
    ▼
"approve this verification"
    │
    ▼
Domain
    │
    ├── validate invariant
    ├── transition state
    └── register event
```

### 5. External DTOs are not application commands

The provider DTO represents an external contract.

Application commands represent application intent.

```text
External DTO
      │
      ▼
Mapper
      │
      ▼
Application Command
```

### 6. Infrastructure implementations are replaceable

Current implementations may use in-memory infrastructure for development and
testing.

Examples:

- `InMemoryWebhookInbox`
- `InMemoryIdentityVerificationRepository`
- `InMemoryEventBus`
- `FakeIdentityVerificationProvider`

These implementations satisfy the same contracts used by the application.

They can later be replaced by:

- Database Repository
- Persistent Webhook Inbox
- Message Broker
- Production Identity Provider Adapter

without changing core domain logic.

## Known Limitations / Future Work

The current implementation intentionally leaves some concerns for future
iterations.

### Persistent Webhook Inbox

The current in-memory implementation is useful for development and testing.

A production implementation should persist webhook processing state.

Possible implementation:

```
Webhook Inbox Table

event_id
status
received_at
processed_at
```

### Transactional Consistency

The current flow conceptually performs:

```text
Repository.save()
       │
       ▼
EventBus.publish()
```

If persistence succeeds but event publication fails, the system may enter an
inconsistent state.

A future implementation may use the Transactional Outbox Pattern:

```text
Transaction
     │
     ├── Save Aggregate
     │
     └── Save Domain Events to Outbox

Commit
     │
     ▼
Outbox Publisher
     │
     ▼
Message Broker / Event Bus
```

This concern is intentionally separated from the current domain modeling.

### Provider Expiration Semantics

The provider may return:

```
EXPIRED
```

The current provider result processing use case does not directly transition
the aggregate for this status.

Expiration semantics may later be handled by an explicit domain policy or
dedicated use case.

### Retry and Failure Recovery

The current `WebhookInbox` flow distinguishes between:

- Acquired
- Processed

Future versions may introduce additional states such as:

- `PROCESSING`
- `PROCESSED`
- `FAILED`

This would allow controlled retries and recovery after failures.

## Principles Used

The module applies several architectural and design principles:

- Domain-Driven Design
- Ports and Adapters
- SOLID
- Dependency Inversion
- Explicit Domain Invariants
- Domain Events
- Idempotency
- Anti-Corruption Layers
- Application Use Case Orchestration

The objective is not to introduce patterns for their own sake.

Each abstraction exists to isolate a specific concern:

```text
Provider Port
    → isolate external identity providers

WebhookInbox
    → isolate webhook idempotency

Aggregate
    → protect lifecycle invariants

Domain Events
    → communicate state changes

Mapper
    → translate external contracts

Use Cases
    → coordinate application behavior
```

## Current Flow Summary

```text
External Identity Provider
        │
        │ Webhook
        ▼
IdentityVerificationController
        │
        ├── Verify Signature
        │
        ├── Deserialize Request
        │
        ▼
DiditWebhookMapper
        │
        ├── Filter relevant events
        │
        ▼
ProcessDiditWebhookUseCase
        │
        ├── WebhookInbox.tryAcquire()
        │
        ▼
ProcessProviderVerificationResultUseCase
        │
        ├── Retrieve provider result
        ├── Load aggregate
        ├── Apply domain transition
        ├── Persist aggregate
        └── Publish domain events
        │
        ▼
WebhookInbox.markAsProcessed()
```

This structure keeps external concerns at the boundaries while preserving the
identity verification lifecycle and business invariants inside the domain.

## Getting Started

### Prerequisites

- Java 17+
- Maven

### Configuration

The application reads the following environment variables at startup
(`src/main/resources/application.yml`):

| Variable | Description |
|---|---|
| `DIDIT_API_KEY` | API key for the Didit identity verification provider |
| `DIDIT_WORKFLOW_ID` | Workflow identifier configured in the Didit dashboard |
| `DIDIT_WEBHOOK_SECRET` | Secret used to verify incoming webhook signatures |

Set them locally before running the app, for example:

```bash
export DIDIT_API_KEY=your_api_key
export DIDIT_WORKFLOW_ID=your_workflow_id
export DIDIT_WEBHOOK_SECRET=your_webhook_secret
```

### Run

```bash
./mvnw spring-boot:run
```

### Test

```bash
./mvnw test
```
