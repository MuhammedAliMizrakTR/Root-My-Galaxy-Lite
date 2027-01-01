# SM-X130 — Upstream değerlendirmesi (kod incelemesi, 2027-01-01)

Bu dosya, port öncesi upstream'lerin **gerçekten** ne içerdiğini kaydeder.
Hiçbiri SM-X130 için hazır destek iddia etmez.

## İncelenenler

| Kaynak | İncelenen commit | İlgili bulgu |
|---|---|---|
| `xorpix/Root-My-Galaxy-Ultra` | `a1f5aa0` (main) | DirtyFrag kataloğu yalnızca SM-S948B/BZIG ve SM-S948W/BZID exact kernel'larını içerir. 6.12 köprü `.ko`'ları per-flavor (kernelsu/…/resukisu) 13544 byte; generic `dirtyfrag-android16-6.12.ko` SHA-256 `9085f394…`. `assets/df/ksud` diabl0w fork build'i. |
| `diabl0w/DFRoot` | `7a6513a` (v4.7+) | `select_ko_image()` Android release + kernel major.minor ile seçer; Android 16 + 6.12 → `dfroot-android16-6.12.ko`. Exact build eşleşmesi aramaz, ama vendor ABI/modversions uyumu **cihazda kanıtlanmadan** varsayılamaz. Samsung için manager: diabl0w KernelSU. Lisans GPL-2.0. |
| `diabl0w/KernelSU` | `76a088c` (main HEAD) | Samsung KDP patch + `late-load --soft-reboot`. UAPI numarası ancak artifact üzerinde okunur; tag yetmez. |
| `BuSung-dev/Root-My-Galaxy-Payloads` | `6e3223e` (main) | `support/targets-v3.json` GhostLock (CVE-2026-43499) payload'larıdır; SM-X130/gta11wifi girdisi **yok**. Şema kuralı: exact model + exact kernelVersions. |
| `polygraphene/DFReroot` | — | Yalnızca persistence kavramı referansı; istenmedikçe uygulanmaz. |
| `mitschud/DirtyFrag` | — | Lisans şartları **incelenmedi/bundlanmadı**; binary bundle edilmeden önce lisans ayrıca doğrulanacak. Bu depoda DirtyFrag binary'si şu an yok. |

## Kritik sonuçlar

1. **RMGU'yu olduğu gibi kopyalamak SM-X130'u desteklemez.** Katalog exact
   profile ister; `DfPort` S26 ailesi içindir. SM-X130 profili profile
   eklenmeden ve exact `uname -r` bilinmeden runtime eşleşmesi üretilemez.
2. **GhostLock/CVE-2026-43499 ve SamTimer yolları kaldırılacak** (talimat).
   Payloads reposundaki targets-v3 girdileri bu yüzden referans alınmaz;
   yalnızca *şema* (exact model+kernel, receipt disiplini) ödünç alınır.
3. **5.10 çelişkisi:** Talimat "5.10 GKI path'ini bağla, 6.12'ye dokunma"
   diyor ama cihazın 6.12.23 olduğu iddia ediliyor. DFRoot seçim mantığı
   Android 16 + 6.12 seçer. Gerçek `uname -r` gelmeden bu çelişki çözülemez;
   profil JSON'unda `gkiSelection.conflictNote` olarak işlendi.
4. **Lite deposu şu an boş:** yalnızca GPL-2.0 `LICENSE` var; uygulama kaynağı,
   Helper kaynağı ve gradle yapısı yok. Bu yüzden bu turda APK üretilemiyor;
   imza workflow'ları kaynak geldiğinde çalışacak şekilde (fail-closed) yazıldı.
   Ayrıca mevcut GPL-2.0 LICENSE, Ultra'dan taşınacak Apache-2.0 kodla aynı
   dosyada birleştirilemez; Apache lisans + NOTICE ayrı dosyalarda korunacak,
   GPL-2.0 KSU/DirtyFrag bileşenleri kendi lisansıyla birlikte taşınacak.
5. **BFU (root-before-first-unlock) Ultra akışı hazır ama koşullu:**
   helper v5 + Root on boot + kayıtlı SU grant + daha önce doğrulanmış manuel
   DirtyFrag run'ı ister. Ultra dokümanı `LOCKED_BOOT_COMPLETED` bekler;
   oysa bu portun talimatı **yalnızca `BOOT_COMPLETED`** diyor (çift-run
   yarışını önlemek için). Taşıma sırasında receiver yalnızca
   `BOOT_COMPLETED` dinleyecek şekilde hizalanacak; BFU kanıtı yine
   locked-boot zamanlamasıyla raporlanacak (bkz. `TEST-PROTOCOL.md`).
   Yani: tetikleyici `BOOT_COMPLETED`, dürüstlük kanıtı locked-boot zaman damgası.
6. **Yerel ortamda JDK/Android SDK yok** → bu sandbox'ta APK derlenemez.
   Derleme ve imza doğrulaması GitHub Actions'ta (MUALIY_* secret'ları) yapılacak.
