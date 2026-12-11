# Ensiklopedia Makhluk Hidup (PBO Java)

## Deskripsi Program

Proyek ini adalah aplikasi Pemrograman Berbasis Objek (PBO) menggunakan Java yang memodelkan klasifikasi makhluk hidup beserta sistem pengelolaan konservasinya.

Fitur utama program:
- **Hierarki Klasifikasi Makhluk Hidup**: Mencakup 27 spesies yang terbagi ke dalam Kingdom Animalia (`Hewan`: Mamalia, Aves, Reptilia, Amfibi, Pisces) dan Kingdom Plantae (`Tumbuhan`: Angiospermae, Gymnospermae, Lumut, Paku) dengan penerapan abstraksi, pewarisan, enkapsulasi, dan polimorfisme.
- **Sistem Pusat Konservasi**: Mengelola registrasi dan pencarian spesimen menggunakan `HashMap`, pengelompokan zona habitat, pencatatan riwayat vitalitas, antrean pemeriksaan satwa menggunakan `LinkedList`, serta penanganan eksepsi kustom (`DataTidakDitemukanException`).
- **Dua Mode Eksekusi**:
  - **Mode GUI (`mahlukhidup.gui.MainGUI`)**: Antarmuka grafis Java Swing bergaya buku terbuka dua halaman untuk menelusuri daftar spesies, memfilter berdasarkan kelompok atau habitat, serta melihat ilustrasi dan detail tiap spesies.
  - **Mode CLI (`mahlukhidup.Main`)**: Demonstrasi berbasis teks di terminal untuk menampilkan hierarki spesies, penggunaan collection, dan exception handling.

## Prasyarat

- Java Development Kit (JDK) sudah terinstal dan perintah `javac` serta `java` tersedia di `PATH`.

## Cara Compile

### Windows

Buka Command Prompt atau PowerShell di direktori proyek, lalu jalankan:

```cmd
compile.bat
```

Script ini akan membuat folder `compile` secara otomatis jika belum ada, mengompilasi seluruh kode Java ke dalam folder `compile`, dan menyalin aset gambar GUI ke dalamnya.

### Linux

Buka terminal di direktori proyek, berikan izin eksekusi pada script (cukup sekali), lalu jalankan:

```bash
chmod +x compile.sh
./compile.sh
```

Script ini akan membuat folder `compile` secara otomatis jika belum ada, mengompilasi seluruh kode Java ke dalam folder `compile`, dan menyalin aset gambar GUI ke dalamnya.

## Cara Menjalankan

Setelah proses kompilasi berhasil, jalankan salah satu perintah berikut dari direktori proyek:

### Mode GUI

```bash
java -cp compile mahlukhidup.gui.MainGUI
```

### Mode CLI

```bash
java -cp compile mahlukhidup.Main
```
