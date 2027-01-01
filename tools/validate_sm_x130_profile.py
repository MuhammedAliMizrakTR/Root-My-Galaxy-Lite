#!/usr/bin/env python3
"""Validate the SM-X130 profile JSON.

Fail-closed checks for the Phase-0 gate: while the exact kernel release is
unknown the profile must stay disabled, must never claim Tested/Verified,
and no artifact may exist without a SHA-256 receipt entry shape.
"""
import json
import re
import sys
from pathlib import Path

SHA256_RE = re.compile(r"^[0-9a-f]{64}$")
FORBIDDEN_MARKERS = ("GhostLock", "SamTimer")
REQUIRED_BEFORE_ENABLE = ("unameRelease", "buildFingerprint", "verifiedBootState")


def validate(profile: dict) -> list[str]:
    errors: list[str] = []
    device = profile.get("device", {})
    identity = device.get("identity", {})

    if device.get("model") != "SM-X130":
        errors.append("device.model must be exactly SM-X130")
    if device.get("codename") != "gta11wifi":
        errors.append("device.codename must be exactly gta11wifi")
    if profile.get("status") != "Unverified candidate":
        errors.append(
            "status must stay 'Unverified candidate' until hardware logs prove otherwise "
            f"(got {profile.get('status')!r})"
        )

    kernel_release = profile.get("kernel", {}).get("kernelRelease")
    if kernel_release is not None:
        if kernel_release not in profile.get("matching", {}).get("kernelVersions", []):
            errors.append("kernel.kernelRelease must be listed in matching.kernelVersions (exact match)")
        if identity.get("unameRelease") not in (None, kernel_release):
            errors.append("device.identity.unameRelease must equal kernel.kernelRelease when both are known")
    if kernel_release is None and profile.get("enabled"):
        errors.append("profile must be disabled while kernel.kernelRelease is null (Phase 0/1 incomplete)")

    if profile.get("enabled"):
        missing = [k for k in REQUIRED_BEFORE_ENABLE if not identity.get(k)]
        if missing:
            errors.append(f"cannot enable: missing identity fields {missing}")
        if kernel_release not in profile.get("matching", {}).get("kernelVersions", []):
            errors.append("cannot enable: kernelRelease must be listed in matching.kernelVersions (exact match)")
        if not profile.get("artifacts"):
            errors.append("cannot enable: no bundled artifacts")
        if not profile.get("receipts"):
            errors.append("cannot enable: no SHA-256 receipts")

    for artifact in profile.get("artifacts", []):
        digest = str(artifact.get("sha256", ""))
        if not SHA256_RE.match(digest):
            errors.append(f"artifact {artifact.get('path')!r} has no valid SHA-256")
        blob = json.dumps(artifact)
        for marker in FORBIDDEN_MARKERS:
            if marker.lower() in blob.lower():
                errors.append(f"artifact {artifact.get('path')!r} references forbidden path {marker!r}")

    receipt_paths = {r.get("path") for r in profile.get("receipts", [])}
    for artifact in profile.get("artifacts", []):
        if artifact.get("path") not in receipt_paths:
            errors.append(f"artifact {artifact.get('path')!r} has no receipt entry")

    if profile.get("manager", {}).get("required", "").startswith("diabl0w/KernelSU") is False:
        errors.append("manager.required must name diabl0w/KernelSU for Samsung (KDP patch mandatory)")

    return errors


def main(argv: list[str]) -> int:
    path = Path(argv[1]) if len(argv) > 1 else Path("profiles/sm-x130-x130xxs2byl2.json")
    profile = json.loads(path.read_text(encoding="utf-8"))
    errors = validate(profile)
    if errors:
        for err in errors:
            print(f"INVALID: {err}")
        return 1
    print(
        f"OK: {path} — status={profile.get('status')!r}, enabled={profile.get('enabled')}, "
        f"artifacts={len(profile.get('artifacts', []))}, phase0={profile.get('phase0', {}).get('verdict')}"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
