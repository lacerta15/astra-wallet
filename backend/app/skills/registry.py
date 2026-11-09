import asyncio
from typing import Any, Dict, List, Optional
from app.agents.providers.base import ToolDefinition
from app.core.logging import logger
from app.skills.base import SkillDefinition


class SkillRegistry:
    def __init__(self):
        self._skills: Dict[str, SkillDefinition] = {}

    def register(self, skill: SkillDefinition):
        self._skills[skill.skill_id] = skill
        logger.info(f"Registered Skill: {skill.skill_id} [{skill.risk_level.value}]")

    def get_skill(self, skill_id: str) -> Optional[SkillDefinition]:
        return self._skills.get(skill_id)

    def list_skills(self) -> List[SkillDefinition]:
        return list(self._skills.values())

    def to_tool_definitions(self) -> List[ToolDefinition]:
        tools: List[ToolDefinition] = []
        for skill in self._skills.values():
            tools.append(
                ToolDefinition(
                    name=skill.skill_id,
                    description=f"[{skill.risk_level.value} RISK] {skill.description}",
                    parameters=skill.parameters_schema,
                )
            )
        return tools

    async def execute_skill(
        self,
        skill_id: str,
        arguments: Dict[str, Any],
        context: Optional[Dict[str, Any]] = None,
    ) -> Dict[str, Any]:
        skill = self.get_skill(skill_id)
        if not skill:
            return {
                "success": False,
                "error": f"SKILL_NOT_FOUND: Skill '{skill_id}' is not registered in the allowlisted tool registry.",
            }

        if not skill.handler:
            return {
                "success": False,
                "error": f"SKILL_UNIMPLEMENTED: Skill '{skill_id}' has no executable handler registered.",
            }

        ctx = context or {}
        try:
            result = await asyncio.wait_for(
                skill.handler(arguments, ctx),
                timeout=float(skill.timeout_seconds),
            )
            return {"success": True, "result": result}
        except asyncio.TimeoutError:
            logger.error(f"Skill '{skill_id}' execution timed out after {skill.timeout_seconds}s")
            return {
                "success": False,
                "error": f"SKILL_TIMEOUT: Execution timed out after {skill.timeout_seconds}s.",
            }
        except Exception as e:
            logger.error(f"Skill '{skill_id}' execution error: {e}")
            return {
                "success": False,
                "error": f"SKILL_EXECUTION_ERROR: {str(e)}",
            }


skill_registry = SkillRegistry()

