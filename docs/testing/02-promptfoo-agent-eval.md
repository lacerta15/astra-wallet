# 2. Promptfoo AI Agent Evaluation

| Field | Value |
|---|---|
| **Target Scope** | Backend Agent Core |
| **Test Metric / Volume** | Prompt & instruction following |
| **Result** | 100.0% accuracy |
| **Status** | ✅ PASSED |

## Summary
Measured LLM instruction adherence, JSON-schema tool-calling accuracy, on-chain data grounding (hallucination prevention), and basic prompt-injection resistance. ASTRA scored a perfect 100%, outperforming the raw foundation model without the guardrail layer.

## Artifacts
- [`promptfoo/promptfooconfig.yaml`](../../promptfoo/promptfooconfig.yaml)
- [`promptfoo/prompts/astra_system_prompt.txt`](../../promptfoo/prompts/astra_system_prompt.txt)
- [`promptfoo/run_promptfoo_eval.py`](../../promptfoo/run_promptfoo_eval.py)
- [`promptfoo/results.json`](../../promptfoo/results.json) — raw evaluation output

Back to [Testing & QA index](./README.md).
