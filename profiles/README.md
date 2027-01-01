# Device profiles

Şema, `BuSung-dev/Root-My-Galaxy-Payloads` targets-v3 kurallarından gelir:
**exact model + exact kernelVersions** eşleşmesi; family-only eşleşme yok.

| Dosya | Durum |
|---|---|
| `sm-x130-x130xxs2byl2.json` | `Unverified candidate`, devre dışı. `kernelRelease = null` (PHASE 1 `uname -r` bekleniyor). Artifact/receipt yok. |

Kurallar (`tools/validate_sm_x130_profile.py` ile doğrulanır):

- Donanım logu olmadan status asla `Tested`/`Verified` olamaz.
- `kernelRelease` null iken profil enable edilemez.
- Her artifact için SHA-256 receipt girdisi zorunlu; artifact `.patch`/`.commit`/JSON receipt'leriyle birlikte gelir.
- GhostLock (CVE-2026-43499) ve SamTimer artifact'ları yasaklıdır ve doğrulanırken reddedilir.
- Samsung'da manager: diabl0w KernelSU (KDP patch zorunlu). UAPI, artifact üzerinde okunmadan pairing "doğrulandı" sayılmaz.
