# Panduan Proyek ExamBrowser Assulhuda (v2)

Paket ini berisi source code lengkap proyek **ExamBrowser Assulhuda** untuk Android (Kotlin + WebView) yang mengarah langsung ke `https://rdmmapasasulhuda.my.id/`, serta sudah dilengkapi workflow otomatis **GitHub Actions** untuk menghasilkan file `.apk`.

## Cara 1: Build Otomatis Tanpa Instal Android Studio (Via GitHub Actions)
1. Ekstrak file `.zip` ini.
2. Buat repositori baru di **GitHub**, lalu unggah seluruh isi folder `ExamBrowserAssulhuda` (pastikan folder `.github/workflows/build-apk.yml` ikut terunggah).
3. Buka tab **Actions** pada repositori GitHub Anda.
4. Tunggu proses *Build Android APK* selesai (sekitar 2–3 menit).
5. Klik hasil *build* yang sudah centang hijau, gulir ke bagian **Artifacts** di paling bawah, lalu unduh **`ExamBrowser-Assulhuda-APK`** yang berisi file `app-debug.apk` siap instal.

## Cara 2: Build Lokal via Android Studio
1. Buka folder `ExamBrowserAssulhuda` menggunakan **Android Studio**.
2. Tunggu proses *Gradle Sync* selesai.
3. Klik menu **Build > Generate Signed App Bundle / APK... > APK**.
4. Buat/pilih *Keystore*, pilih *Build Variant* **release**, lalu klik **Create / Finish**.
5. Ambil file `.apk` di `app/release/app-release.apk`, lalu bagikan dan instal di HP Android siswa.
