# Intelligent Document Processing System

## 🧠 SYSTEM OVERVIEW
This project is an enterprise-grade Intelligent Document Processing (IDP) backend system built using:
* Java 17
* Spring Boot
* MySQL
* Micrometer + Actuator
The system is designed with the following principles:
* Deterministic execution
* Explicit state transitions
* Failure-first architecture
* Strong observability
* Safe incremental evolution
* Strict separation of concerns
AI integration is being introduced only after the system reached architectural maturity.

## 🏗️ HIGH-LEVEL ARCHITECTURE

Controller Layer
    ↓
Orchestrator Layer (Workflow Owner)
    ↓
Service Layer (Extraction / Validation / Processing)
    ↓
Repository Layer
    ↓
Database

New (Day 12+):

ExtractionCoordinator
    ├── Rule Engine
    ├── AI Engine (Shadow Mode)
    ├── Normalization Layer
    └── Selection Policy


## 🔄 CORE WORKFLOW (CURRENT PRODUCTION FLOW)

POST /api/invoices/upload
    ↓
Invoice stored (status = UPLOADED)

POST /api/invoices/{id}/process
    ↓
InvoiceProcessingOrchestrator.process()

Steps:

1. Validate invoice
2. Move status → PROCESSING
3. Extract data (Rule-based)
4. Populate entity
5. Post-process
6. Business validation
7. Persist
8. Status → PROCESSED / FAILED


## 🧱 EXISTING COMPONENTS 

### 📌 1. Invoice Entity
Fields:
* id
* filePath
* invoiceNumber
* vendorName
* totalAmount
* status
* failureReason
* retryCount

### 📌 2. State Machine

UPLOADED → PROCESSING → PROCESSED
                      → FAILED

Invalid transitions are blocked.

### 📌 3. Rule-Based Extraction
Service:

RuleBasedInvoiceExtractionService

Logic:
* Extract text using PDFBox
* Regex-based extraction:
    * invoiceNumber
    * vendorName
    * totalAmount
Example:

Pattern.compile("(?i)(total amount|grand total)...")


### 📌 4. InvoiceProcessingOrchestrator
Key responsibilities:

public void process(Long invoiceId)

Steps:
* Fetch invoice
* Validate
* Update status
* Extract
* Populate fields
* Post-process
* Business validation
* Persist
* Handle failure via FailureService

### 📌 5. Failure Handling
* Failure always persisted
* Uses REQUIRES_NEW transaction
* Failure reasons:
    * BUSINESS_VALIDATION_FAILED
    * INTERNAL_SERVER_ERROR

### 📌 6. Retry System
Endpoint:

POST /api/invoices/{id}/retry

Rules:
* Only FAILED invoices
* Reset state → UPLOADED
* Clear failure metadata
* Increment retry count

### 📌 7. Observability 
Metrics:
* document.processing.invocations
* document.processing.duration
* document.processing.failures
* document.processing.retries
All metrics:
* Bounded labels
* Prometheus compatible
* No dynamic cardinality

## 🚧 CURRENT STATE (IN PROGRESS)
You are implementing AI Shadow Mode Integration.

### 🧠 NEW ARCHITECTURE 

📦 New Packages

service.extraction.model
service.extraction.engine
service.extraction.policy
service.extraction.coordinator
service.normalization
metrics


### 📌 1. New Data Model
ExtractionResult (NEW)

Map<String, Object> extractedData
List<NormalizationIssue> issues
EngineType source
Double confidence
String modelVersion

Supports:
* Raw data
* Canonical data
* AI metadata
* Partial results

NormalizationIssue

field
rawValue
NormalizationReason


EngineType

RULE
AI


### 📌 2. Normalization Layer
StandardNormalizationService
Responsibilities:
* Copy raw data
* Apply FieldNormalizers
* Collect issues
* Return canonical result
Never throws. Never validates.

FieldNormalizers
CurrencyNormalizer
* Remove symbols
* Parse BigDecimal
* Handle invalid formats
DateNormalizer
* Parse to LocalDate

### 📌 3. Extraction Engines
RuleBasedExtractionEngine
* Wraps existing logic
* Outputs new ExtractionResult
AIExtractionEngine (Stub)
Returns:

totalAmount = "1200"
confidence = 0.90
modelVersion = "mock-v1"

No real AI yet.

### 📌 4. ExtractionCoordinator
Core logic:

ruleRaw = ruleEngine.extract()
ruleClean = normalize(ruleRaw)

try:
    aiRaw = aiEngine.extract()
    aiClean = normalize(aiRaw)
    compare(ruleClean, aiClean)
catch:
    record failure

return ruleClean

Rule is authoritative.

### 📌 5. SelectionPolicy (Shadow Mode)
* Compares normalized results
* Records:
    * match
    * mismatch
* Does NOT change output

### 📌 6. Metrics Layer
ExtractionMetrics:
* extraction.match
* extraction.mismatch
* extraction.ai.failure
* extraction.invocations



### 🔜 FUTURE PHASES
Phase 2 — Assist Mode
* AI fills missing fields
Phase 3 — Confidence Selection
* AI vs Rule decision
Phase 4 — Real AI Integration
* OpenAI / LLM call
* Timeout + retry
* Circuit breaker

### 🧠 FINAL SYSTEM CHARACTERISTICS
You now have a system that is:
* Deterministic
* Observable
* Extensible
* AI-ready
* Failure-safe
* Testable
* Incrementally evolvable

## 🏁 FINAL NOTE
This is no longer just a backend.
Its a 
Document Intelligence Platform
