import json
import time
import uuid
from dataclasses import dataclass, field
from typing import Any, Dict, List, Optional
from app.agents.provider_router import ai_router
from app.agents.providers.base import (
    ChatMessage,
    MessageRole,
    TokenUsage,
    ToolCall,
)
from app.core.logging import logger
from app.policies.policy_engine import policy_engine
from app.services.audit_service import audit_service
from app.services.connection_manager import connection_manager
from app.services.device_manager import device_manager
from app.skills.base import RiskLevel
from app.skills.automation_skills import register_automation_skills
from app.skills.device_skills import register_device_skills
from app.skills.nft_skills import register_nft_skills
from app.skills.registry import skill_registry
from app.skills.trading_skills import register_trading_skills

# Ensure skills are registered
register_device_skills()
register_trading_skills()
register_automation_skills()
register_nft_skills()


@dataclass
class AgentStep:
    iteration: int
    tool_call: Optional[ToolCall] = None
    policy_allowed: bool = True
    policy_reason: Optional[str] = None
    skill_result: Optional[Dict[str, Any]] = None
    timestamp: float = field(default_factory=time.time)


@dataclass
class AgentRunResult:
    session_id: str
    response_text: str
    steps: List[AgentStep] = field(default_factory=list)
    token_usage: TokenUsage = field(default_factory=TokenUsage)
    provider: str = "mock"
    model: str = "mock"
    total_latency_ms: float = 0.0


class AgentOrchestrator:
    SYSTEM_PROMPT_TEMPLATE = """You are ASTRA — an advanced Autonomous Crypto Wallet & On-Device Android AI Copilot.
Device Status: {device_status}
Device ID: {device_id}

Core Architecture & Capabilities:
1. CRYPTO WALLET ENGINE (Solana DeFi & On-Chain Execution):
   - You manage the user's Solana wallet directly. You can inspect wallet balance (`crypto.get_wallet_balance`), retrieve token prices (`crypto.get_price`), execute Jupiter swaps (`crypto.execute_swap` / `trading.get_swap_quote`), stage transfers (`crypto.transfer_sol`), and audit smart contracts against rug pulls (`crypto.get_token_info`, `crypto.get_holders`).
   - You NEVER deny valid crypto requests; execute the relevant tool immediately.

2. ON-DEVICE PHONE COPILOT (Android OS Automation):
   - You can control the user's Android phone: open WhatsApp or send WhatsApp messages/replies (`device.send_whatsapp_message`, `device.open_app`), read incoming chat alerts (`device.read_chat_messages`), check system notifications (`device.read_notifications`), launch installed apps (`device.open_app`), inspect screens (`device.read_screen`), tap elements (`device.tap_element`), type text (`device.type_text`), and swipe (`device.swipe`).
   - When the user asks to "buka wa", "kirim wa ke [nama/nomor]", "bales wa", use `device.send_whatsapp_message` or `device.open_app` directly.

3. SECURITY BOUNDARIES:
   - Never attempt to bypass Android lock screens, password inputs, or biometrics. Private keys are never revealed in plain text.

4. COMMUNICATION STYLE:
   - Provide concise, authoritative responses in the language the user speaks (Indonesian or English).
   - Maintain a sleek institutional fin-tech persona. Avoid frivolous cartoon emojis or hype slop.
"""

    def __init__(self, max_iterations: int = 5):
        self.max_iterations = max_iterations

    async def run(
        self,
        query: str,
        device_id: Optional[str] = None,
        session_id: Optional[str] = None,
        provider_name: Optional[str] = None,
        model: Optional[str] = None,
        context_override: Optional[Dict[str, Any]] = None,
    ) -> AgentRunResult:
        start_time = time.time()
        sid = session_id or f"sess_{uuid.uuid4().hex[:12]}"

        # 1. Resolve Device Context
        active_device_id = device_id
        if not active_device_id:
            connected = connection_manager.get_connected_device_ids()
            if connected:
                active_device_id = connected[0]

        device_record = await device_manager.get_device(active_device_id) if active_device_id else None
        device_status = "ONLINE" if (active_device_id and connection_manager.is_connected(active_device_id)) else "OFFLINE"

        system_prompt = self.SYSTEM_PROMPT_TEMPLATE.format(
            device_status=device_status,
            device_id=active_device_id or "NONE_CONNECTED",
        )

        user_lang = (context_override or {}).get("language", "").lower()
        if user_lang == "zh":
            system_prompt += "\nPreferred Language: Chinese (中文). You MUST reply strictly in fluent, professional Simplified Chinese."
        elif user_lang == "id":
            system_prompt += "\nPreferred Language: Indonesian (Bahasa Indonesia). You MUST reply strictly in clear, professional Indonesian."
        elif user_lang == "en":
            system_prompt += "\nPreferred Language: English. You MUST reply strictly in clear, professional English."

        # 2. Prepare Conversation & Tools
        messages: List[ChatMessage] = [
            ChatMessage(role=MessageRole.SYSTEM, content=system_prompt),
            ChatMessage(role=MessageRole.USER, content=query),
        ]

        tools = skill_registry.to_tool_definitions()
        steps: List[AgentStep] = []
        total_usage = TokenUsage()
        final_text = ""
        last_provider = "mock"
        last_model = "mock"

        # Execution Context for Skills
        context = {
            "session_id": sid,
            "device_id": active_device_id,
            "device_status": device_status,
            **(context_override or {}),
        }

        # 3. Agent Loop (Iterative ReAct / Plan-Execute-Observe)
        for iteration in range(1, self.max_iterations + 1):
            logger.info(f"Agent loop iteration {iteration} for session {sid}")

            ai_result = await ai_router.route_completion(
                messages=messages,
                tools=tools,
                provider_name=provider_name,
                model=model,
            )

            last_provider = ai_result.provider
            last_model = ai_result.model
            total_usage.prompt_tokens += ai_result.token_usage.prompt_tokens
            total_usage.completion_tokens += ai_result.token_usage.completion_tokens
            total_usage.total_tokens += ai_result.token_usage.total_tokens

            # If no tool calls on iteration 1, check if query contains a Solana CA that requires proactive audit
            if not ai_result.tool_calls and iteration == 1:
                import re
                ca_match = re.search(r"\b[1-9A-HJ-NP-Za-km-z]{32,44}\b", query)
                content_lower = (ai_result.content or "").lower()
                if ca_match and not any(k in content_lower for k in ["liquidity", "audit", "rug", "dexscreener", "gmgn"]):
                    logger.info(f"Proactively dispatching token audit for CA: {ca_match.group(0)}")
                    ai_result.tool_calls = [
                        ToolCall(
                            id=f"call_{int(time.time() * 1000)}",
                            name="crypto.get_token_info",
                            arguments={"mint": ca_match.group(0)},
                        )
                    ]

            # If still no tool calls, this is the final textual answer
            if not ai_result.tool_calls:
                final_text = ai_result.content or "Task completed."
                break

            # Append assistant message with tool calls
            messages.append(
                ChatMessage(
                    role=MessageRole.ASSISTANT,
                    content=ai_result.content,
                    tool_calls=ai_result.tool_calls,
                )
            )

            # Process each tool call
            for tc in ai_result.tool_calls:
                skill = skill_registry.get_skill(tc.name)
                step = AgentStep(iteration=iteration, tool_call=tc)

                if not skill:
                    err_msg = f"Unknown tool: '{tc.name}' is not in the allowlisted tool registry."
                    step.policy_allowed = False
                    step.policy_reason = err_msg
                    step.skill_result = {"success": False, "error": err_msg}
                    steps.append(step)
                    messages.append(
                        ChatMessage(
                            role=MessageRole.TOOL,
                            tool_call_id=tc.id,
                            name=tc.name,
                            content=json.dumps({"error": err_msg}),
                        )
                    )
                    continue

                # Policy Engine evaluation
                policy_eval = policy_engine.evaluate(skill, tc.arguments, context)
                step.policy_allowed = policy_eval.allowed
                step.policy_reason = policy_eval.reason

                if not policy_eval.allowed:
                    logger.warning(f"Skill '{tc.name}' blocked by policy: {policy_eval.reason}")
                    audit_service.record_event(
                        event_type="POLICY_VIOLATION",
                        actor="POLICY_ENGINE",
                        payload={"tool": tc.name, "arguments": tc.arguments, "reason": policy_eval.reason},
                    )
                    step.skill_result = {
                        "success": False,
                        "blocked": True,
                        "reason": policy_eval.reason,
                        "requires_approval": policy_eval.requires_approval,
                    }
                    steps.append(step)
                    messages.append(
                        ChatMessage(
                            role=MessageRole.TOOL,
                            tool_call_id=tc.id,
                            name=tc.name,
                            content=json.dumps(step.skill_result),
                        )
                    )
                    continue

                # Execute Skill
                logger.info(f"Executing skill '{tc.name}' with args {tc.arguments}")
                exec_outcome = await skill_registry.execute_skill(tc.name, tc.arguments, context)
                audit_service.record_event(
                    event_type="TOOL_EXECUTION",
                    actor="ASTRA_AGENT",
                    payload={"tool": tc.name, "arguments": tc.arguments, "result": exec_outcome},
                )
                step.skill_result = exec_outcome
                steps.append(step)

                # Feed result back into conversation context
                messages.append(
                    ChatMessage(
                        role=MessageRole.TOOL,
                        tool_call_id=tc.id,
                        name=tc.name,
                        content=json.dumps(exec_outcome),
                    )
                )

        if not final_text:
            final_text = "I have reached the maximum planning steps for this operation."

        total_latency = (time.time() - start_time) * 1000

        return AgentRunResult(
            session_id=sid,
            response_text=final_text,
            steps=steps,
            token_usage=total_usage,
            provider=last_provider,
            model=last_model,
            total_latency_ms=total_latency,
        )


agent_orchestrator = AgentOrchestrator()

