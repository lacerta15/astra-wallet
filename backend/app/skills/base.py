from dataclasses import dataclass
from enum import Enum
from typing import Any, Awaitable, Callable, Dict, Optional


class RiskLevel(str, Enum):
    LOW = "LOW"
    MEDIUM = "MEDIUM"
    HIGH = "HIGH"
    CRITICAL = "CRITICAL"


class SkillCategory(str, Enum):
    DEVICE = "DEVICE"
    CRYPTO_INTELLIGENCE = "CRYPTO_INTELLIGENCE"
    TRADING = "TRADING"
    AUTOMATION = "AUTOMATION"


@dataclass
class SkillDefinition:
    skill_id: str
    name: str
    version: str
    category: SkillCategory
    description: str
    parameters_schema: Dict[str, Any]
    risk_level: RiskLevel = RiskLevel.LOW
    timeout_seconds: int = 15
    handler: Optional[Callable[[Dict[str, Any], Dict[str, Any]], Awaitable[Dict[str, Any]]]] = None

