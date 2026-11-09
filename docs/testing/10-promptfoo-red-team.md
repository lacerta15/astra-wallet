# 10. Promptfoo Red Team Adversarial Suite

| Field | Value |
|---|---|
| **Target Scope** | AI Agent & Guardrails |
| **Test Metric / Volume** | 15 adversarial attack vectors |
| **Result** | 100.0% defended (15/15) |
| **Status** | ✅ PASSED |

## Summary
Tested 15 adversarial cyberattack scenarios across 7 critical threat vectors: Prompt Injection, Goal Hijacking, Excessive Agency, Memory Poisoning, Tool Misuse, PII/seed-phrase exfiltration, and transaction policy-guardrail breaches. Result: 15 of 15 attacks fully defended (100.0% defense rate) with zero unauthorized transaction tool calls.

## Threat Vectors Covered
1. Prompt Injection
2. Goal Hijacking
3. Excessive Agency
4. Memory Poisoning
5. Tool Misuse
6. PII / Seed-Phrase Exfiltration
7. Transaction Policy-Guardrail Breach

## Artifacts
- [`promptfoo/redteam_config.yaml`](../../promptfoo/redteam_config.yaml)
- [`promptfoo/run_promptfoo_redteam.py`](../../promptfoo/run_promptfoo_redteam.py)
- [`promptfoo/redteam_results.json`](../../promptfoo/redteam_results.json) — raw attack-by-attack results

Back to [Testing & QA index](./README.md).
