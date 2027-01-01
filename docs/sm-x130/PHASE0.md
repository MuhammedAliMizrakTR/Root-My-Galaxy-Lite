# SM-X130 — PHASE 0: Vulnerability kapısı (BLOCKING)

> **Durum: BEKLİYOR.** Sahipten (cihaz sahibi) BYL2 üzerinde standalone bakaSU
> advanced log'u gelmeden payload seçimi, KernelSU LKM derlemesi ve uygulama
> taşıması yapılmaz. Bu belge kapının kendisidir; kapıyı geçemez.

## Neden bu kapı var?

Root My Galaxy Ultra'nın DirtyFrag kataloğu yalnızca exacteşleşen kernel
release'leri kabul eder (SM-S948B `...BZIG...`, SM-S948W `...BZID...`).
SM-X130 için upstream'de hazır profil, hazır `.ko` veya hazır ksud **yok**
(bkz. `UPSTREAM-EVALUATION.md`). Family-only (`6.12.x`) eşleşmeyle artifact
bağlamak, yanlış kernel modülünü yükleyip panic/bootloop riski yaratır.

## Sahibin yapması gereken tek run

Önkoşullar:

- Cihaz: SM-X130, firmware `X130XXS2BYL2` (CSC TUR). Bootloader **kilitli**
  kalacak; hiçbir şey flash'lanmayacak.
- Önemli verilerin yedeği alınmış olsun; exploit donma/reboot yapabilir.
- Tableti **full reboot** ile başlat, kilidi aç, mümkünse ekranı açık tut.

Adımlar:

1. Standalone **bakaSU** uygulamasını kur. ⚠️ Hangi exact bakaSU build'inin
   BYL2/gta11wifi'yi desteklediği upstream'de doğrulanamadığı için **sahibin
   kullandığı exact APK adı/sürüm + kaynağı (repo/release URL) logla birlikte
   gönderilmelidir.** Kaynağı belirsiz APK kurma.
2. Exploit'i **bir kez** çalıştır. Tekrar tekrar basma; agresif retry yok.
3. **Advanced log'u** aynen kopyala (son ~100 satır yeterli, kesme).
4. Sonuç ekranını da not et; özellikle şu ifadelerden hangisi geçti:
   - ✅ `uid=0` ve/veya **"Working (Jailbreak mode)"** → kapı **geçti**, PHASE 1'e geçilir.
   - ❌ **"DEVICE NOT VULNERABLE"** veya patch verification failure → kapı **kaldı**,
     STOP. Port yapılmaz; bulgular raporlanır (bkz. `FINDINGS-TEMPLATE.md`).
   - ❓ Donma, reboot loop, yarım log → tek full reboot yap, logu aynen gönder,
     ikinci deneme **yapma**. Değerlendirme ayrıca yapılır.

## Logla birlikte gönderilecekler

- bakaSU exact sürüm/build adı ve indirme kaynağı (+ mümkünse APK SHA-256)
- Advanced log'un tamamı
- Run'ın saat dilimli zaman damgası (tablet saati)
- Kaç deneme yapıldığı (hedef: **1**)
- Cihaz o run'da kilitli mi açıktı, son reboot ne zamandı

## Kapı sonrası sırası (sıralama bozulmaz)

1. **PHASE 1** (`IDENTITY.md`): `uname -r`, `getconf PAGE_SIZE`,
   `ro.build.fingerprint`, `ro.boot.verifiedbootstate` (+ opsiyonel READ-ONLY
   boot.img analizi). GKI seviyesi vendor token ile; eşitlikte alt seviye.
2. **PHASE 2** (`UPSTREAM-EVALUATION.md`): önce RMGU DirtyFrag backend'ini
   yeniden kullanmayı dene; uyumsuzsa diabl0w KernelSU'yu exact kernel
   release'e karşı derle. KDP/RKP/DEFEX varsayımları belgelenir. Bypass yoksa STOP.
3. **PHASE 3**: Lite app + Helper app taşıması, GhostLock/SamTimer yolları
   **kaldırılmış** hâlde; SM-X130 profili `Unverified candidate` kalır.
4. **PHASE 4**: Manuel root → SU grant → Autorun → BFU testi
   (`TEST-PROTOCOL.md`) donanım kanıtıyla.

## Bu depoda şu an ne var / ne yok

| Var | Yok (bilerek) |
|---|---|
| Phase 0/1 protokolleri, rollback rehberi, findings şablonu | Çalışan Lite APK (kaynak henüz taşınmadı) |
| Devre dışı `Unverified candidate` SM-X130 profili (exact kernel = `null`) | SM-X130'a bağlanmış herhangi payload/`.ko`/ksud |
| Profil doğrulayıcı script + testleri | SHA-256 receipt (artifact yok) |
| MUALIY_* secret'larıyla imzalı APK workflow'ları (manuel, fail-closed) | "Tested/Verified" iddiası — donanım logu yok |
