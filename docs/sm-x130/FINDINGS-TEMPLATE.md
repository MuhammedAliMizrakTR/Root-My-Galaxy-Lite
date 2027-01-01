# SM-X130 — Bulgular / test raporu şablonu

Bu dosyayı kopyala, doldur, loglarla birlikte gönder. Bilmediğin alanı
tahmin etme; `bilinmiyor` yaz.

## Cihaz kimliği

- Model: SM-X130
- Codename: gta11wifi
- Firmware incremental: X130XXS2BYL2 (CSC: ___)
- `uname -r`: ___
- `getconf PAGE_SIZE`: ___
- `ro.build.fingerprint`: ___
- `ro.boot.verifiedbootstate`: ___
- Bootloader durumu (locked): ___
- Knox warranty (0x0 olmalı): ___

## PHASE 0 (standalone bakaSU)

- bakaSU exact sürüm/build adı: ___
- APK kaynağı (repo/release URL): ___
- APK SHA-256: ___
- Run sayısı: ___ (hedef 1)
- Sonuç: [ ] uid=0 / Working (Jailbreak mode)  [ ] DEVICE NOT VULNERABLE  [ ] patch verification failure  [ ] diğer: ___
- Advanced log (ekle): ___

## PHASE 2 (payload / manager)

- Denenen backend: diabl0w KernelSU (UAPI: ___)
- Denenen artifact + SHA-256: ___
- Sonuç: [ ] yüklendi + su çalıştı  [ ] modül yükleme engellendi (mesaj: ___)  [ ] panic/reboot  [ ] diğer: ___

## PHASE 4 (autorun / BFU) — zaman damgaları

- Full reboot zamanı: ___
- Helper tetik zamanı: ___
- Root doğrulama zamanı (`uid=0`): ___
- İlk unlock zamanı: ___
- BFU sonucu: [ ] confirmed-before-unlock  [ ] timing-unconfirmed  [ ] after-unlock
- Aynı boot'ta ikinci attempt engellendi mi? [ ] evet [ ] hayır
- Safe Mode testi: [ ] erken autorun atlandı [ ] atlanmadı [ ] yapılmadı

## Olaylar

- Donma/reboot sayısı: ___
- Son başarılı aşama: ___
- Kurtarma adımları: ___
- Ekran görüntüsü/log ekleri: ___

## Karar

- [ ] Kapı aşıldı, bir sonraki phase'e geçilebilir
- [ ] STOP — bulgular: ___
