# SM-X130 — PHASE 1: Cihaz kimliği

Phase 0 log'u geldikten **sonra** doldurulur. Hiçbir değer tahminle doldurulmaz;
`profiles/sm-x130-x130xxs2byl2.json` içindeki `null` alanlar buradan beslenir.

## ADB / Termux ile alınacak değerler (salt-okunur)

```sh
uname -r
uname -a
getconf PAGE_SIZE
getprop ro.build.fingerprint
getprop ro.boot.verifiedbootstate
getprop ro.product.model
getprop ro.product.device
getprop ro.build.version.incremental
getprop ro.build.version.sdk
# Knox / warranty durumu cihaz sahibi tarafından Ayarlar > Hakkında üzerinden teyit edilir (0x0 olmalı)
```

Kayıt:

| Alan | Değer | Nereden |
|---|---|---|
| `uname -r` (full kernel release) | `6.12.23-android16-5-abX130XXS2BYL2-4k` ✅ (ekran görüntüsü, 2027-01-01) | RMG Next test ekranı |
| `getconf PAGE_SIZE` | `4096` ✅ (ekran: arm64-v8a (4K)) | RMG Next test ekranı |
| `ro.build.fingerprint` | _(bekliyor)_ | yukarıdaki çıktı |
| `ro.boot.verifiedbootstate` | _(bekliyor)_ | yukarıdaki çıktı |
| Model / codename | SM-X130 / gta11wifi (kernel string `abX130XXS2BYL2` ile teyitli) | ekran + getprop |

## Opsiyonel: BYL2 boot.img READ-ONLY analizi

Firmware paketi varsa **yalnızca okuma** yapılır; cihaza hiçbir şey yazılmaz,
flash edilmez:

- AP tar içinden `boot.img.lz4` çıkar, LZ4 aç.
- Header version, page size, kernel size oku.
- Kernel içinden release string'i (`Linux version ...`) ve varsa
  `IKCONFIG`/BTF varlığını not et.
- Çıktı: header alanları + release string + SHA-256. boot.img'nin kendisi
  repoya **girmez** (büyük + lisans/dağıtım sorunu).

## GKI seviye seçimi

- Önce **vendor token** (release string'indeki `androidXX` eki).
- Eşitlik hâlinde **alt seviyeyi** seç; asla overshoot etme.
- ⚠️ Çelişki notu: Talimatta hem "kernel family 6.12.23" hem
  "5.10 GKI path'ini bağla, 6.12 path'lerine dokunma" yazıyor. BYL2
  Android 16 iddia edildiği için DFRoot seçimi `android16 + 6.12` olur.
  5.10 yalnızca gerçek `uname -r` 5.10 gösterirse devreye girer.
  **Karar, `uname -r` çıktısına göre verilir; çıktı gelmeden seçim yok.**

## Platform varsayımları (PHASE 2 öncesi dürüstlük listesi)

MediaTek MT6789 vendor kernel'ında Samsung'a özgü korumaların durumu
**bilinmiyor**. Her biri için kanıt durumu:

- Samsung KDP: bilinmiyor — diabl0w KernelSU'nun KDP patch'i Samsung
  cihazlarda zorunlu sayılıyor; MTK vendor kernel'ında karşılığı var mı, kanıt yok.
- Samsung RKP: bilinmiyor.
- DEFEX: DFRoot LKM'si DEFEX bypass'ı içeriyor; bu kernel'da DEFEX var mı, kanıt yok.
- Modül yükleme politikası (vendor_modprobe / imza zorunluluğu): bilinmiyor.

Modül yükleme bloklanır ve belgelenmiş, yayınlanmış bir bypass yoksa:
**STOP ve rapor.** Brute-force yok, rastgele offset yok.

## GKI kararı (2027-01-01, uname ile kapandı)

Vendor token `android16` + kernel `6.12` → seçim **android16/6.12** (5.10 değil).
Exact artifact bağlama hâlâ yok: vermagic/modversions bu vendor kernel'da doğrulanmadı.
