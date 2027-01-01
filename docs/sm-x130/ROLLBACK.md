# SM-X130 — Hata / rollback rehberi

## Sert kurallar (deneme öncesi oku)

- Bootloader **kilitli kalır**. boot/recovery/vbmeta'ya **hiçbir yazma yok**;
  AVB trip'leyecek hiçbir şey yok; Odin flash yok; Knox 0x0 bozulmaz.
- Başarısız/yarıda kalan denemeden sonra **full reboot** yapmadan tekrar deneme.
  Soft reboot yeni attempt için sayılmaz (one-attempt-per-kernel-boot).
- Donma olursa güç tuşuna basılı tutarak kapat, sonra normal aç.

## Duruma göre kurtarma

| Durum | Yapılacak |
|---|---|
| Bootloop / açılışta takılma | Gücü kapat. Açarken **Volume-Down** basılı tut → **Safe Mode**. Safe Mode'da erken autorun atlanır. Orada Lite/Helper içinde "Root on boot" ve "Root before first unlock"u kapat (veya uygulamayı kaldır), sonra normal reboot. |
| Root çalışıyor ama bir modül boot'u bozuyor | Manager/host üzerinden "Disable KSU modules" ile başlatmayı dene; modülü devre dışı bırak, normal reboot. |
| Deneme sonrası root yok | Logu sakla, full reboot et, tek deneme daha yap. İkinci başarısızlıkta dur ve raporla; brute-force yapma. |
| Uygulama sürekli attempt yapıyor | 5 dakikada 3 unresolved attempt interlock'u receiver'ı devre dışı bırakmalı. Olmuyorsa uygulamayı kaldır: geçici root zaten reboot'ta düşer. |
| Yanlış backend seçildi | Full reboot → doğru backend (diabl0w KernelSU) ile tek deneme. Backend değişimi aynı boot'ta yapılmaz. |
| UTF/GKI şüphesi (kernel mismatch) | Denemeyi durdur. Profil exact kernel ister; `uname -r` yeniden alınıp profil güncellenmeden artifact bağlama. |

## Kalıcı hasar şüphesi

Bu port yalnızca uygulama tarafı değişiklik yapar; kalıcı partition yazımı
tasarım gereği yoktur. Cihaz normal açılıyorsa, geçici root bir full reboot ile
tamamen düşer ve cihaz stok hâle (kilitli BL, Knox 0x0) döner. Normal
açılmıyorsa:

1. Safe Mode'a girmeyi dene (Volume-Down).
2. Olmazsa cihazı kapat, bu rehberi ve logları sakla; **recovery/boot
   flash'lamaya kalkma** — önce bulgular raporlanır.

## Raporlama

Her olay `FINDINGS-TEMPLATE.md` ile raporlanır: son başarılı aşama, log,
zaman damgaları, kaç attempt yapıldığı, reboot sayısı.
