# ADR 0003: Phase 2 — AI Provider Router, Skill Engine & Agent Orchestrator

## Status
Accepted

## Context
ASTRA requires an intelligent agent layer that coordinates high-level user intents, device actions, cryptocurrency intelligence, and trading workflows.
According to the Master Engineering Principles:
1. Provider-Agnostic AI Layer: Must support OpenAI, Anthropic Claude, and Google Gemini through typed adapters without leaking provider specifics into business logic.
2. Skill-Based Capabilities: All tools must be registered in an allowlisted tool registry with strict input schemas, permission requirements, risk tiers, and timeouts. Arbitrary code/shell execution is prohibited.
3. Policy & Approval Boundaries: The LLM plans and suggests actions; it never directly signs transactions or bypasses security policies.
4. Auditable Operations: Every plan step, tool invocation, token count, and execution outcome must be deterministically logged.

## Architecture

```
User Message
    │
    ▼
[ Agent Loop Orchestrator ]
    │
    ├── 1. Context Retrieval (Device Status, Active Skills, Telemetry)
    │
    ├── 2. AI Provider Router (Gemini / Claude / OpenAI / Mock)
    │       └── Normalized Schema & Fallback
    │
    ├── 3. Tool Call Extraction & Validation (Pydantic Typed Schemas)
    │
    ├── 4. Policy Engine (Risk Evaluation & Permission Guard)
    │       ├── High/Critical Risk -> Requires User Approval
    │       └── Low/Medium Permitted -> Execute
    │
    ├── 5. Skill Registry Execution
    │       ├── Device Skills -> Dispatched to POCO X6 Pro via WebSocket
    │       └── Intelligence Skills -> Backend Service Execution
    │
    └── 6. Observation & Final Synthesis Response
```

## Decisions

1. **Provider Normalization**:
   - Create `BaseAIProvider` with standard `generate_plan(messages, available_tools) -> AICompletionResult`.
   - Implement `OpenAIProvider`, `AnthropicProvider`, `GeminiProvider`, and `MockAIProvider`.
   - Never silently switch to an unrecorded model.

2. **Skill Engine**:
   - Create `SkillDefinition` model capturing ID, category, risk level (`LOW`, `MEDIUM`, `HIGH`, `CRITICAL`), input schema, and execution handler.
   - Initial Device Skills:
     - `device.open_app` (LOW risk)
     - `device.read_screen` (LOW risk)
     - `device.tap_element` (MEDIUM risk)
     - `device.type_text` (MEDIUM risk)
     - `device.swipe` (LOW risk)
     - `device.read_notifications` (MEDIUM risk)
     - `device.capture_screen` (MEDIUM risk)

3. **Orchestrator Execution**:
   - Tool calling loop with step limit (max 5 iterations) to prevent runaway recursive execution.
   - When a device skill is called, orchestrator automatically dispatches to target paired device via `command_dispatcher.dispatch(device_id, action, payload, wait_for_result=True)`.
   - Result is piped back into LLM memory as a tool result message for synthesis.

4. **Testing Strategy**:
   - Deterministic testing with `MockAIProvider` verifying multi-turn intent resolution, tool dispatch, and blocked action handling without external API costs or network flakiness.

