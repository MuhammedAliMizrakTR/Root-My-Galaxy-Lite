#!/usr/bin/env python3
"""Build the SM-X130 candidate kernelsu.ko locally (mirror of CI workflow).

Canonical path is .github/workflows/build-x130-kernel-ko.yml, which follows
diabl0w/KernelSU's own ddk-lkm.yml at the pinned commit. This script is the
local reproduction: it runs the same DDK container build for android16-6.12.

    python3 tools/build_x130_kernelsu_ko.py [--engine docker|podman] [--out DIR]

Requires a container engine and network access to ghcr.io. The produced
module is an UNVERIFIED candidate for kernel
6.12.23-android16-5-abX130XXS2BYL2-4k until a working su is observed.
"""
import argparse
import hashlib
import json
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

KSU_REPO = "https://github.com/diabl0w/KernelSU.git"
KSU_COMMIT = "76a088c5fbff0ec0e5e2a14372e892c1e06da319"
DDK_IMAGE = "ghcr.io/ylarod/ddk-min:android16-6.12-20260828"
KMI = "android16-6.12"
TARGET_KERNEL = "6.12.23-android16-5-abX130XXS2BYL2-4k"


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--engine", default="docker", choices=["docker", "podman"])
    ap.add_argument("--out", default="artifacts/sm-x130")
    args = ap.parse_args()

    out = Path(args.out)
    out.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix="x130-ksu-") as td:
        work = Path(td)
        subprocess.run(["git", "clone", "--depth", "1", KSU_REPO, str(work / "ksu")], check=True)
        subprocess.run(["git", "-C", str(work / "ksu"), "checkout", KSU_COMMIT], check=True)
        mount = str(work / "ksu").replace("\\", "/")
        subprocess.run(
            [
                args.engine, "run", "--rm", "--privileged",
                "-v", f"{mount}:/src", "-w", "/src/kernel",
                DDK_IMAGE, "sh", "-c",
                "CONFIG_KSU=m CC=clang make KSU_PACKAGE_NAME=me.weishu.kernelsu",
            ],
            check=True,
        )
        ko = work / "ksu" / "kernel" / "kernelsu.ko"
        if not ko.is_file():
            raise SystemExit(f"build did not produce {ko}")
        # Strip inside-identical bytes: llvm-strip via container is done in CI;
        # locally keep the built file as-is and record its digest.
        data = ko.read_bytes()
        dest = out / f"{KMI}_kernelsu.ko"
        dest.write_bytes(data)

    digest = hashlib.sha256(dest.read_bytes()).hexdigest()
    receipt = {
        "artifact": dest.name,
        "sha256": digest,
        "size": dest.stat().st_size,
        "targetKernel": TARGET_KERNEL,
        "kmi": KMI,
        "sourceRepo": "https://github.com/diabl0w/KernelSU",
        "sourceCommit": KSU_COMMIT,
        "ddkImage": DDK_IMAGE,
        "status": "Unverified candidate — hardware su proof pending",
    }
    (out / "kernelsu-ko-build-receipt.json").write_text(json.dumps(receipt, indent=2) + "\n")
    (out / f"{dest.name}.sha256").write_text(f"{digest}  {dest.name}\n")
    print(json.dumps(receipt, indent=2))
    return 0


if __name__ == "__main__":
    sys.exit(main())
