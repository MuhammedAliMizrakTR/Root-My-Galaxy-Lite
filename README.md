# Root My Galaxy Lite

Cheap Samsung tablets için geçici root denemeleri. Şu an yalnızca
**Galaxy Tab A11 (SM-X130, gta11wifi)** hedefleniyor; daha fazla cihaz
zamanla eklenecek.

> [!WARNING]
> Bu depo şu an **PHASE 0 kapısında**: SM-X130 için henüz çalışan APK,
> payload veya doğrulanmış destek **yoktur**. Destek iddiası, cihaz sahibi
> BYL2 üzerinde standalone bakaSU'dan `uid=0` / "Working (Jailbreak mode)"
> logu gönderip PHASE 1 kimlik değerleri (`uname -r` vb.) gelmeden yapılamaz.
> Detay: [`docs/sm-x130/PHASE0.md`](docs/sm-x130/PHASE0.md).

## SM-X130 (experimental)

Kapsam ve sınırlar (dürüst liste):

- Hedef: SM-X130 (`gta11wifi`), firmware `X130XXS2BYL2` (CSC TUR),
  One UI 8.0 / Android 16, kernel `6.12.23-android16-5-abX130XXS2BYL2-4k`
  (ekran görüntüsüyle teyitli), 4 KB page. Exact profile'a bağlanmış
  artifact henüz yok; DirtyFrag bu cihazda çöküyor (log bekleniyor),
  GhostLock sürüm testi ise kernel'in fix altında olduğunu gösterdi.
- Yöntem (planlanan): mevcut **DirtyFrag (CVE-2026-43284)** backend'i,
  diabl0w KernelSU manager'ı ile. **GhostLock/CVE-2026-43499 ve SamTimer
  yolları kaldırıldı** — bu repoda yoktur, olmayacaktır.
- Bootloader kilitli kalır, Knox 0x0 korunur, boot/recovery/vbmeta'ya yazma
  yok, Odin flash yok. Yalnızca uygulama tarafı değişiklik.
- Durum: **`Unverified candidate`** — donanım kanıtı olmadan
  "Tested/Verified" denmez. Profil:
  [`profiles/sm-x130-x130xxs2byl2.json`](profiles/sm-x130-x130xxs2byl2.json)
  (devre dışı).
- Kurtarma: başarısız denemede full reboot; bootloop'ta açılışta
  **Volume-Down → Safe Mode**, autorun'u kapat. Ayrıntı:
  [`docs/sm-x130/ROLLBACK.md`](docs/sm-x130/ROLLBACK.md).

Belgeler:

- [PHASE 0 kapısı](docs/sm-x130/PHASE0.md) — önce oku
- [PHASE 1 kimlik](docs/sm-x130/IDENTITY.md)
- [Upstream değerlendirmesi](docs/sm-x130/UPSTREAM-EVALUATION.md)
- [Sahip test protokolü](docs/sm-x130/TEST-PROTOCOL.md)
- [Hata / rollback](docs/sm-x130/ROLLBACK.md)
- [Bulgular şablonu](docs/sm-x130/FINDINGS-TEMPLATE.md)

## İmzalı APK'lar

GitHub Actions'ta **manuel** "Build signed APKs (Lite + Helper)" workflow'u,
repo secret'larıyla (`MUALIY_KEYSTORE_BASE64`, `MUALIY_STOREPASSWORD`,
`MUALIY_KEY_ALIAS`, `MUALIY_KEYPASSWORD`) `:app` ve `:d2helper` release
APK'larını imzalar ve SHA-256 receipt ile artifact yükler. Uygulama kaynağı
PHASE 0 sonrası taşındığında workflow çalışır hâle gelir; o zamana kadar
fail-closed davranır (bilerek).

Güncelleme kanalı: bu repo —
<https://github.com/MuhammedAliMizrakTR/Root-My-Galaxy-Lite/releases>

## Lisans ve krediler

- Bu deponun `LICENSE` dosyası GPL-2.0'dır.
- Root My Galaxy Ultra'dan taşınacak kod **Apache-2.0** lisansıyla, kendi
  LICENSE/NOTICE metinleriyle korunacaktır (bkz. `NOTICE.md`).
- DirtyFrag/DFRoot ve KernelSU bileşenleri **GPL-2.0** şartlarına tabidir ve
  lisansları bileşenle birlikte taşınacaktır.
- SM-X130 port: **Muhammed Ali**
  ([@MuhammedAliMizrakTR](https://github.com/MuhammedAliMizrakTR))

Teşekkürler / upstream:

- [xorpix/Root-My-Galaxy-Ultra](https://github.com/xorpix/Root-My-Galaxy-Ultra) — uygulama + Helper + DirtyFrag backend + `docs/root-before-unlock.md` referansı
- [diabl0w/DFRoot](https://github.com/diabl0w/DFRoot) — DirtyFrag (CVE-2026-43284) upstream
- [diabl0w/KernelSU](https://github.com/diabl0w/KernelSU) — Samsung KernelSU (KDP patch, late-load soft reboot)
- [BuSung-dev/Root-My-Galaxy-Payloads](https://github.com/BuSung-dev/Root-My-Galaxy-Payloads) — targets-v3 exact-match şeması ve receipt disiplini
- [polygraphene/DFReroot](https://github.com/polygraphene/DFReroot) — persistence kavramları (uygulanmadı)
