import re
from dataclasses import dataclass
from typing import Any, Dict, Optional
from app.core.security import verify_approval_token
from app.skills.base import RiskLevel, SkillDefinition


@dataclass
class PolicyEvaluationResult:
    allowed: bool
    requires_approval: bool
    risk_level: RiskLevel
    reason: Optional[str] = None


class PolicyEngine:
    FORBIDDEN_ARGUMENT_PATTERNS = [
        re.compile(r"(?i)\b(seed\s*phrase|recovery\s*phrase|private\s*key|mnemonic)\b"),
    ]

    def evaluate(
        self,
        skill: SkillDefinition,
        arguments: Dict[str, Any],
        context: Optional[Dict[str, Any]] = None,
    ) -> PolicyEvaluationResult:
        # 1. Argument validation: prevent passing sensitive credentials into skills
        args_str = str(arguments)
        for pattern in self.FORBIDDEN_ARGUMENT_PATTERNS:
            if pattern.search(args_str):
                return PolicyEvaluationResult(
                    allowed=False,
                    requires_approval=False,
                    risk_level=skill.risk_level,
                    reason="POLICY_VIOLATION: Injection of cryptographic seed phrases or private keys is prohibited.",
                )

        # 2. Risk tier enforcement
        if skill.risk_level == RiskLevel.CRITICAL:
            # Critical risk skills always require an explicit, cryptographically verified user approval token
            approval_token = (context or {}).get("approval_token")
            if not approval_token or not verify_approval_token(approval_token, skill.skill_id):
                return PolicyEvaluationResult(
                    allowed=False,
                    requires_approval=True,
                    risk_level=RiskLevel.CRITICAL,
                    reason="CRITICAL_RISK: Action requires explicit cryptographic user authorization token before execution.",
                )

        if skill.risk_level == RiskLevel.HIGH:
            user_confirmed = (context or {}).get("user_confirmed", False)
            if not user_confirmed:
                return PolicyEvaluationResult(
                    allowed=False,
                    requires_approval=True,
                    risk_level=RiskLevel.HIGH,
                    reason="HIGH_RISK: User confirmation required to proceed with this operation.",
                )

        # 3. Passed policy evaluation
        return PolicyEvaluationResult(
            allowed=True,
            requires_approval=False,
            risk_level=skill.risk_level,
            reason="Policy check passed",
        )


policy_engine = PolicyEngine()

