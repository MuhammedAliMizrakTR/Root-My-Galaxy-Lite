# Root My Galaxy Lite

Cheap Samsung tablets için geçici root denemeleri. Şu an yalnızca
**Galaxy Tab A11 (SM-X130, gta11wifi)** hedefleniyor; daha fazla cihaz
zamanla eklenecek.

> [!WARNING]
> Durum: DirtyFrag exploit'i SM-X130'da **SUCCESS** oluyor ancak stock
> KernelSU modülü saniyeler içinde cihazı hard-freeze yapıyor (sahip
> bildirimi, 2027-01-01). Bu cihaza özel derlenmiş `kernelsu.ko` + gömülü
> `ksud-x130` artık repoda ve Lite APK'sında; **donanım retesti henüz
> yapılmadı**, bu yüzden destek hâlâ `Unverified candidate`'tır.
> Detay: [`docs/sm-x130/ROUTE-ANALYSIS.md`](docs/sm-x130/ROUTE-ANALYSIS.md).

## SM-X130 (experimental)

Kapsam ve sınırlar (dürüst liste):

- Hedef: SM-X130 (`gta11wifi`), firmware `X130XXS2BYL2` (CSC TUR),
  One UI 8.0 / Android 16, kernel `6.12.23-android16-5-abX130XXS2BYL2-4k`
  (ekran görüntüsüyle teyitli), 4 KB page. Exact profile'a bağlanmış
  cihaza özel `kernelsu.ko` derlendi (DDK android16-6.12, receipt'li);
  GhostLock/Shizuku yolları kaldırıldı.
- Yöntem: mevcut **DirtyFrag (CVE-2026-43284)** backend'i. Her KernelSU
  varyantı kendi daemon'ı ve gömülü `kernelsu.ko`'su ile gelir (bkz. tablo).
  **GhostLock/AZHL ve Shizuku kaldırıldı** — uygulama DirtyFrag-only,
  Shizuku'suz çalışır; SM-X130 profili yalnızca DirtyFrag'e bağlıdır.

### Backends and manager apps (SM-X130 / RGML)

Her varyant için ayrı driver/daemon çifti paketlenmiştir; seçili varyant
uçtan uca (profil → daemon → manager eşleşmesi → kurulu tespiti) aynı
varyantla çalışır. Varyant kurulu değilse aşağıdaki **ZIP linki tarayıcıda
açılır ve indirme başlar** (içi manager APK; çıkarıp kur).

| Backend | Driver / UAPI | Manager sources |
|---|---|---|
| KernelSU | `32778 / 7` | [Manager APK (ZIP)](https://nightly.link/tiann/KernelSU/actions/runs/51957293983/manager.zip) · [Official build](https://github.com/tiann/KernelSU/actions/runs/51957293983) |
| KernelSU-Next | `33769 / 7` | [Manager APK (ZIP)](https://nightly.link/KernelSU-Next/KernelSU-Next/actions/runs/51958879144/manager.zip) · [Official build](https://github.com/KernelSU-Next/KernelSU-Next/actions/runs/51958879144) |
| BakaSU | `35353 / 7` | [Manager APKs (ZIP)](https://nightly.link/Baka-SU/BakaSU/actions/runs/51916724429/Manager-release.zip) · [Official build](https://github.com/Baka-SU/BakaSU/actions/runs/51916724429) |
| KowSU | `32805 / 7` | [Manager APK (ZIP)](https://nightly.link/KOWX712/KernelSU/actions/runs/50653182071/manager.zip) · [Official build](https://github.com/KOWX712/KernelSU/actions/runs/50653182071) |
| SukiSU Nova | `35204 / 7` | [Manager APK](https://codeberg.org/zako_nya/SukiSU/releases/download/manager-ci/SukiSU_Nova_v3.0.0-r1_35201-arm64-v8a-release.apk) · [Official build](https://codeberg.org/zako_nya/SukiSU/releases/tag/manager-ci) |

SM-X130'da her varyant, android16-6.12 için cihaza özel derlenmiş
`kernelsu.ko` gömülü kendi daemon'ını kullanır (`artifacts/sm-x130/`,
receipt'li; BakaSU/KernelSU-Next/KowSU ikilileri
`artifacts/sm-x130/flavors/` altında). Başka kernela derlenmiş paketli
daemon'lar bu cihazı dondurduğu için kullanılmaz; SukiSU Nova'nın cihaz
ikilisi henüz derlenmediğinden SM-X130'da kapalıdır. Varyant ikilileri
cihazda doğrulanmadı (unverified). Helper APK'sı her
release'te `RootMyGalaxyLiteHelper.apk` adıyla da bulunur; uygulama
"Helper kur" dendiğinde önce son release helper'ını dener.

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
