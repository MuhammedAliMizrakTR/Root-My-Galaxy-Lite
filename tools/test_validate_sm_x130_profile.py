import copy
import json
import unittest
from pathlib import Path

from validate_sm_x130_profile import validate

PROFILE = Path(__file__).resolve().parent.parent / "profiles" / "sm-x130-x130xxs2byl2.json"


class ProfileTest(unittest.TestCase):
    def setUp(self):
        self.profile = json.loads(PROFILE.read_text(encoding="utf-8"))

    def test_shipped_profile_is_valid_but_disabled(self):
        self.assertEqual(validate(self.profile), [])
        self.assertFalse(self.profile["enabled"])

    def test_cannot_claim_verified(self):
        bad = copy.deepcopy(self.profile)
        bad["status"] = "Verified"
        self.assertTrue(any("Unverified candidate" in e for e in validate(bad)))

    def test_known_kernel_must_be_in_matching_versions(self):
        bad = copy.deepcopy(self.profile)
        bad["matching"]["kernelVersions"] = []
        self.assertTrue(any("matching.kernelVersions" in e for e in validate(bad)))

    def test_cannot_enable_without_kernel_release(self):
        bad = copy.deepcopy(self.profile)
        bad["enabled"] = True
        bad["kernel"]["kernelRelease"] = None
        bad["device"]["identity"]["unameRelease"] = None
        self.assertTrue(any("kernelRelease is null" in e for e in validate(bad)))

    def test_artifact_requires_sha256_and_receipt(self):
        bad = copy.deepcopy(self.profile)
        bad["artifacts"] = [{"path": "payload.ko", "sha256": "xyz"}]
        errors = validate(bad)
        self.assertTrue(any("SHA-256" in e for e in errors))
        self.assertTrue(any("no receipt" in e for e in errors))

    def test_ghostlock_artifact_rejected(self):
        bad = copy.deepcopy(self.profile)
        bad["artifacts"] = [{"path": "GhostLock.so", "sha256": "0" * 64}]
        bad["receipts"] = [{"path": "GhostLock.so", "sha256": "0" * 64}]
        self.assertTrue(any("forbidden" in e for e in validate(bad)))


if __name__ == "__main__":
    unittest.main()
