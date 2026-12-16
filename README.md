# BBCTS3 - Android App (Tema Biru Dongker)

Aplikasi Android Push-to-Talk (PTT) ala HT **BBCTS3** untuk terhubung ke server **TeamSpeak 3 (TS3)** dengan antarmuka **Biru Dongker (Deep Navy Blue)**.

## Fitur Utama
- **Beranda & Kontrol Cepat**: Indikator status server, pemilihan channel, slider volume cepat, badge bitrate (`Opus 64 kbps`), dan tombol PTT kapsul besar (`Tahan` / `Ketuk`).
- **Menu Lengkap**:
  - **Koneksi**: Server default (pin), sambung otomatis, nyala saat boot, bebaskan penghemat baterai, sambung ulang tanpa batas, mode simulasi, pencadangan & pemulihan Unique ID / Identity TS3, dan log koneksi.
  - **Suara**: Sensitivitas mikrofon, volume penerimaan, pilihan kualitas suara kirim (`Hemat 16`, `Seimbang 24`, `Jernih 40`, `HD 64 kbps`), pereda bising, kompresor mikrofon, SQL mikrofon & penerimaan, suara jernih, dan bass.
  - **Bicara & Tombol**: Tombol PTT layar, cara bicara (`Tahan`/`Ketuk`), tombol PTT melayang, gaya tombol (`Kapsul`/`Blok`/`Slim`), pasangan tombol fisik HT, headset/Bluetooth PTT, dan bunyi roger beep (`Klasik`/`Lembut`/`Pip`).
  - **Tampilan**: Orientasi layar, layar menyala (`Ikuti sistem`, `Selalu`, `5/10/30 menit`), nyalakan layar saat ada suara, info masuk/keluar, mode HT, dan ukuran huruf mode HT.

## Cara Build Menjadi File `.APK` Lewat GitHub (Otomatis)
1. Buat repository baru di **GitHub**.
2. Ekstrak file ZIP ini, lalu upload seluruh isinya ke repository GitHub Anda.
3. Buka tab **Actions** di repository GitHub Anda -> pilih workflow **Build Android APK** -> klik **Run workflow** (atau otomatis berjalan saat Anda push kode).
4. Setelah selesai (centang hijau), scroll ke bagian **Artifacts** di halaman workflow tersebut dan unduh **`BBCTS3-Debug-APK`**.

## Integrasi Native TeamSpeak 3 SDK (Opsional untuk Produksi Penuh)
Struktur proyek sudah menyiapkan `Ts3ClientEngine.kt` yang menangani soket UDP port `9987` (`TS3INIT1`) dan perekaman audio `AudioRecord`. Untuk enkripsi penuh protokol TS3 komersial/server publik, letakkan library native `libts3client.so` (dari TeamSpeak 3 Client SDK) ke folder `app/src/main/jniLibs/arm64-v8a/`.
