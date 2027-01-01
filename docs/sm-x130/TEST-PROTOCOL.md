# SM-X130 — Sahip test protokolü (cihazda, adım adım)

> Önkoşul: PHASE 0 geçti (`uid=0` / "Working (Jailbreak mode)") ve PHASE 1
> kimlik değerleri geldi. Bu protokol olmadan "çalışıyor" denmez.
> **Her başarısız denemeden sonra FULL reboot yap; aynı boot'ta retry yok.**

## A. Manuel root

1. Tableti full reboot et, kilidi aç.
2. Lite uygulamasında model + kernel'in **exact** eşleştiğini kontrol et;
   ekran "Unverified candidate" dışı bir şey söylüyorsa dur ve raporla.
3. Backend: **diabl0w KernelSU** (Samsung zorunluluğu). Root run'ı başlat.
4. Sonuç ekranını + advanced log'u sakla (zaman damgalı).
5. Manager'da backend'in "working" olduğunu doğrula; UAPI numarasını not et.

## B. SU grant

1. Lite uygulamasına manager üzerinden superuser izni ver.
2. Uygulama içinden `su -c id` benzeri doğrulama çalıştır → `uid=0` bekle.
3. Grant'in "remember/remember forever" (kalıcı) olduğunu doğrula.

## C. Autorun (Root on boot)

1. Önce manuel run başarılı olmadan bu ayarı açma.
2. "Root on boot"u aç, uygulamayı bir kez açıp politikayı kaydetmesini bekle.
3. Full reboot et, **kilit açmadan önce** bir süre bekle; sonra kilidi aç ve
   manager'da root'un aktif olduğunu kontrol et.
4. Logda `BOOT_COMPLETED` tetiklemesini ve tek-attempt kuralını doğrula.
   İkinci bir exploit run'ı aynı boot'ta **olmamalı**.

## D. BFU — Root before first unlock (dürüstlük testi)

1. Helper v5'in aktif olduğunu doğrula ("Update helper"/activate adımları,
   Ultra `docs/root-before-unlock.md` ile aynı).
2. "Root before first unlock"u aç (Root on boot açıkken).
3. **Full reboot et ve PIN ekranında kal.** Kilidi açma.
4. Opsiyonel ADB kontrolü (cihaz açıksa):
   `adb shell su -c id` → `uid=0` ise kanıt güçlüdür.
5. Şimdi kilidi aç. Log zaman damgalarını ilk-unlock zamanı ile karşılaştır:

| Sonuç | Anlamı | Raporda yazılır |
|---|---|---|
| `confirmed-before-unlock` | Locked-boot kanıtı + unlock öncesi `uid=0`, kilitli cihazda doğrulama | ✅ BFU çalıştı |
| `timing-unconfirmed` | Root var ama zamanlama kanıtı eksik | ⚠️ "BFU çalıştı" **denmez** |
| `after-unlock` | Root ancak unlock sonrası | ❌ BFU başarısız (normal autorun çalışmış olabilir) |

6. Ekran görüntüsü/log zamanları: boot zamanı, helper tetik zamanı, root
   doğrulama zamanı, ilk unlock zamanı — dördü de rapora girer.

## Interlock kontrolleri

- Aynı kernel boot'ta ikinci deneme engelleniyor mu? (KernelBootClaim)
- 5 dakika içinde 3 çözülememiş attempt → receiver devre dışı kalıyor mu?
- Safe Mode'da erken autorun atlanıyor mu? (bkz. `ROLLBACK.md`)

## Rapor

`FINDINGS-TEMPLATE.md` doldurulur; loglar kişisel tanımlayıcılar temizlenerek
eklenir. Donanım logu yoksa profil `Unverified candidate` kalır.
