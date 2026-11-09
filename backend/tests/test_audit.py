import pytest
from app.services.audit_service import AuditService, GENESIS_HASH


def test_audit_service_initialization_and_genesis(tmp_path):
    test_file = str(tmp_path / "test_audit.jsonl")
    service = AuditService(persistence_file=test_file)

    assert len(service._chain) >= 1
    genesis = service._chain[0]
    assert genesis.sequence == 1
    assert genesis.event_type == "SYSTEM_GENESIS"
    assert genesis.prev_hash == GENESIS_HASH
    assert len(genesis.curr_hash) == 64


def test_audit_service_hash_chaining(tmp_path):
    test_file = str(tmp_path / "test_audit_chain.jsonl")
    service = AuditService(persistence_file=test_file)

    # Record 3 events
    e1 = service.record_event("DEVICE_PAIRED", "USER", {"deviceId": "poco_x6_01"})
    e2 = service.record_event("TOOL_EXECUTION", "ASTRA", {"tool": "crypto.get_price", "mint": "BONK"})
    e3 = service.record_event("KILL_SWITCH_TOGGLED", "SECURITY", {"active": True})

    assert e1.sequence == 2
    assert e2.sequence == 3
    assert e3.sequence == 4

    # Verify cryptographic linking
    assert e1.prev_hash == service._chain[0].curr_hash
    assert e2.prev_hash == e1.curr_hash
    assert e3.prev_hash == e2.curr_hash

    # Validate overall chain integrity
    is_valid, err = service.verify_chain_integrity()
    assert is_valid is True
    assert err is None


def test_audit_service_tamper_detection(tmp_path):
    test_file = str(tmp_path / "test_tamper.jsonl")
    service = AuditService(persistence_file=test_file)

    service.record_event("TRANSFER", "USER", {"amountSol": 1.0, "recipient": "Alice"})
    service.record_event("TRANSFER", "USER", {"amountSol": 2.0, "recipient": "Bob"})

    # Valid before tampering
    is_valid, _ = service.verify_chain_integrity()
    assert is_valid is True

    # Tamper with the payload of entry #2
    service._chain[1].payload["amountSol"] = 100.0  # Fraudulent manipulation!

    # Verifier must detect tamper
    is_valid_after, err = service.verify_chain_integrity()
    assert is_valid_after is False
    assert "Tampered record at sequence #2" in err

