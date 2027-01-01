# SM-X130 — Rota analizi: DirtyFrag neden çöküyor olabilir, doğru yol hangisi?

> Tarih: 2027-01-01. Neyin kanıtlandığı, neyin kanıtlanmadığı ve sıradaki
> adımın ne olduğu burada ayrılır. **Tahminle offset/artifact uydurulmaz.**

## Kanıt envanteri

| Kanıt | Ne kanıtlar | Ne kanıtlamaz |
|---|---|---|
| Ekran görüntüsü (Topatam Next, CVE-2026-43499 Test): kernel `6.12.23-android16-5-abX130XXS2BYL2-4k`, ABI `arm64-v8a (4K)`, sonuç "This phone can still be rooted", fix `6.12.86` | Exact kernel release + 4K page (PHASE 1 kısmen kapandı). Kernel, 43499 fix'inin altında → sürüm testi "durmadı" | Root **değil**. DirtyFrag/bakaSU `uid=0` kanıtı **değil**. Bu ekran yalnızca vulnerability varlığını söyler: *"Once a payload covers this model and kernel, a run here should work"* |
| Sahip bildirimi: "DirtyFrag da çöküyor, exploit yapamıyor" | DirtyFrag rotası bu cihazda şu an çalışmıyor | Hangi aşamada çöktüğü bilinmiyor (log yok): patch mi, `.ko` yükleme mi, ksud mı, uygulama mı? |

Yani PHASE 0 (DirtyFrag `uid=0`) **hâlâ açık değil**; PHASE 1'in kernel kısmı kapandı.
Kalan PHASE 1: `ro.build.fingerprint`, `ro.boot.verifiedbootstate`.

## Rota A — DirtyFrag (CVE-2026-43284), talimatın asıl istediği yol

Mevcut zincir: splice ile `libc++.so` page-cache patch → init'te shellcode →
`dfroot.ko` insmod (vendor_modprobe) → DEFEX bypass → ksud late-load.

Bu cihazda çökmenin olası (henüz **hipotez**, logla ayırt edilecek) sebepleri:

1. **Modül uyumsuzluğu (en olası):** Generic `android16-6.12.ko`, başka bir GKI
   prebuilt'ine (ör. 6.12.69 sınıfı) karşı derlenmiş. Bizim kernel
   `6.12.23-android16-5-abX130XXS2BYL2-4k` — Samsung/MediaTek vendor kernel'i.
   vermagic ve/veya `CONFIG_MODVERSIONS` CRC'leri uyuşmazsa insmod reddedilir
   ya da yüklenirse struct/sembol farkı panic yapar.
2. **Hook yerleşimi:** Ultra `DF_ORIGIN.md`'de belgeli: `elf_parser.c` shellcode'u
   segment sonuna körlemesine yazarsa bazı `libc++.so` build'lerinde komşu sayfayı
   bozup init ailesini SIGSEGV/panic'e düşürür (issue #68 kök sebebi). MT6789
   One UI 8.0 libc++ build'i aynı dersi tekrarlayabilir.
3. **DEFEX/KDP farkı:** DFRoot LKM, Samsung DEFEX sembollerini kprobe/intikâl ile
   baypas etmeye çalışır. MTK vendor kernel'ında bu semboller yoksa ya da KDP
   modül yüklemeyi engellerse zincir o aşamada ölür. (Bunların varlığı bu
   kernel'da **bilinmiyor**.)
4. **crash_dump köprüsü:** splicehelper'ın `crash_dump64` üzerinden
   `vendor_file` okuması bu firmware'de çalışmayabilir (SELinux etiketi farkı).

Rota A'yı düzeltmenin doğru yolu (brute-force değil):
DFRoot advanced log'u ile aşamayı bul → gerekirse `dfroot.ko` + diabl0w KernelSU
`.ko`'yu **bu exact kernel'ın header'larına** (android16-6.12 GKI, vendor token
`abX130XXS2BYL2`) ve cihazdan çıkarılan modversiyonlara (`extract_target_symvers.py`)
karşı derle → SHA-256 receipt ile bağla → tek deneme.

## Rota B — GhostLock (CVE-2026-43499), ekran görüntüsünün gösterdiği yol

- Ekran, bu kernel'da 43499'un **patch'li olmadığını** kanıtlıyor (fix: 6.12.86).
- Ama RMG Next/Payloads'ta bu kernel için **kayıtlı payload yok** (sahip doğruladı).
- Port = Payloads `docs/PORTING.md` prosedürü: BYL2 `boot.img`'yi READ-ONLY çıkar,
  BTF'ten onlarca offset'i (task_struct, file_operations, logger, boot_id, wq…)
  tek tek türet, `target.h` profili yaz, app payload derle, Samsung KDP'li
  KernelSU `.ko` + ksud'yi exact kernel'e derle, receipt'le.
- En yakın referans tablet profili `gts10pwifi-X820XXSBDZI2` (SM-X820, 6.1.145)
  bile "deneysel, cihazda koşulmadı, OOPS riski var" uyarısıyla duruyor.
  Yani bu rota büyük iş + cihaz iterasyonu ister; offset tahmin edilemez.
- ⚠️ **Yetki çelişkisi:** İlk talimat GhostLock'u *"just remove them"* diyordu.
  Bu rotanın açılması için sahibin o talimatı açıkça revize etmesi gerekir.

## Karar matrisi

| Sıradaki adım | Kimden | Kapıyı ne yapar |
|---|---|---|
| DFRoot/bakaSU advanced log (çökme aşaması görünmeli) | Sahip | Rota A hipotezini ayırt eder |
| `ro.build.fingerprint` + `ro.boot.verifiedbootstate` | Sahip | PHASE 1'i kapatır |
| Rota kararı (A mı, B mi, önce A olmazsa B mi) | Sahip | Yetki çelişkisini çözer |
| BYL2 boot.img (opsiyonel, read-only analiz) | Sahip/firmware | İki rotada da modversiyon/BTF kanıtı |

İki rotada da ortak ilk adım aynı: **logu al, aşamayı gör.** Log olmadan
"kesin doğru yol" denemez; ama exploit yüzeyinin açık olduğu artık kanıtlı
(sürüm: 6.12.23 < fix 6.12.86; DirtyFrag tarafı patch'lenmemiş olsa bile
zincir bu vendor kernel'da tutmuyor).

## Ek (2027-01-01 akşamı): DirtyFrag SUCCESS + hard freeze → proper ko

Sahip bildirimi: *"DirtyFrag başarılı oluyor ama exploit success, saniyesinde
cihaz freeze oluyor ve hard crash."* Yani page-cache patch ve köprü `.ko`
yüklemesi çalışıyor; donma, KernelSU modülünün yüklendiği aşamada. Bu,
vulnerability kapısının DirtyFrag için **geçildiğini** (exploit primitive
çalışıyor) ama driver aşamasının bu vendor kernel'da tutmadığını gösterir.

Yapılan:

1. Ultra app + Helper (d2helper) Lite tabanı olarak taşındı, Lite olarak
   markalandı, güncelleme kanalı bu repoya çevrildi.
2. `DfPort.x130Firmware` exact BYL2 kimliği + `DfCatalog` X130 dalı eklendi:
   tek profil, **diabl0w ksud** asset'i.
3. Proper ko CI'da derlendi (run 53184863970):
   `ghcr.io/ylarod/ddk-min:android16-6.12-20260828` içinde diabl0w/KernelSU
   `@76a088c`, `CONFIG_KSU=m CC=clang make KSU_PACKAGE_NAME=me.weishu.kernelsu`.
   - `artifacts/sm-x130/android16-6.12_kernelsu.ko` — 418856 B,
     SHA-256 `9e3b301d…a1d84`, vermagic `6.12.76-4k … modversions aarch64`
   - `app/src/main/assets/df/ksud-x130` — gömülü ko'lu ksud, 4097680 B,
     SHA-256 `55ec5fc5…596c` (DfCatalog `DF_X130_KSUD_*` pinlendi)
4. GhostLock (CVE-2026-43499) **B planı** olarak duruyor; SM-X130'a bağlı değil.

Dürüst sınır: ko, DDK android16-6.12 prebuilt kernel'ine (6.12.76) karşı
derlendi; cihaz kernel'i `6.12.23-android16-5-abX130XXS2BYL2-4k`. ksud manuel
loader vermagic'i değiştirip sembolleri ismen çözüyor ama struct-layout /
modversiyon uyumsuzluğu sürerse freeze tekrarlayabilir. Hükmü cihaz testi
verecek: yeni APK ile tek deneme → sonuç `su -c id` + log.

Freeze tekrarlarsa sıradaki adım: BYL2 boot/vendor_boot'tan target symvers
çıkarıp ko'yu audit etmek (`kernelsu/tools/audit_module_against_target.py`),
gerekirse Samsung kernel kaynağına karşı derlemek. Rastgele offset yok.
