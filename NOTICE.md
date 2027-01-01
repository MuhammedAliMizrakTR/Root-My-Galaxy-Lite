# NOTICE — lisanslar ve upstream kredileri

Bu depo birden çok lisans altında bileşen barındıracaktır. Her bileşen kendi
lisansıyla taşınır; lisans metinleri bileşenin yanında korunur.

## Root My Galaxy Ultra (Apache-2.0)

- Kaynak: https://github.com/xorpix/Root-My-Galaxy-Ultra
- Lisans: Apache License 2.0 (taşındığında `LICENSE`/`NOTICE` metinleri
  upstream ile birlikte gelir; upstream credits korunur).
- Bu portta uygulama ve Helper app, DirtyFrag backend'i ve
  root-before-first-unlock akışı bu kaynaktan taşınacaktır
  (GhostLock/M3Q ve SamTimer yolları **hariç** — kaldırıldı).

## DirtyFrag — DFRoot (GPL-2.0)

- Kaynak: https://github.com/diabl0w/DFRoot (CVE-2026-43284)
- Lisans: GPL-2.0. `mitschud/DirtyFrag` binary'leri lisans şartları
  doğrulanmadan bundle **edilmez**.
- SM-X130'a özel artifact bağlanmadan önce her binary için SHA-256 receipt zorunludur.

## KernelSU — diabl0w fork (GPL-2.0)

- Kaynak: https://github.com/diabl0w/KernelSU
- Samsung cihazlarda KDP patch ve `late-load --soft-reboot` desteği nedeniyle
  zorunlu manager/driver çifti. GPL-2.0 şartları korunur.

## Payload şeması referansı

- https://github.com/BuSung-dev/Root-My-Galaxy-Payloads — targets-v3
  exact model+kernel eşleşmesi ve artifact receipt biçimi referansı.
  (GhostLock/CVE-2026-43499 payload'ları bu porta dahil değildir.)

## Port kredisi

- SM-X130 port: Muhammed Ali — https://github.com/MuhammedAliMizrakTR
