# Harvest Moon: Save the Homeland — Android Native Prototype

Prototype awal aplikasi Android native menggunakan Kotlin.

## Isi versi 0.1.0
- Main menu awal.
- Halaman Asset Manager.
- Pemilih folder data menggunakan Android Storage Access Framework.
- Penyimpanan URI folder yang dipilih.
- GitHub Actions untuk membangun APK debug.

## Build melalui GitHub Actions
1. Buat repository GitHub.
2. Upload/push seluruh isi folder project ini ke branch `main`.
3. Buka tab **Actions**.
4. Jalankan workflow **Android APK** atau tunggu workflow berjalan setelah push.
5. Unduh artifact `harvest-moon-native-debug`.

## Build lokal
Memerlukan JDK 17, Android SDK Platform 35, Build Tools 35.0.0, dan Gradle 8.11.1.

```bash
gradle assembleDebug
```

APK akan berada di:
`app/build/outputs/apk/debug/app-debug.apk`

## Catatan
Ini belum merupakan game yang dapat dimainkan. Project ini adalah kerangka aplikasi native. Renderer, parser/decoder HDA, sistem animasi, gameplay, audio, dan save/load belum dibuat.

Tidak ada executable PS2 maupun aset game yang disertakan. Gunakan dump game milik sendiri untuk pengembangan lokal. Jangan mendistribusikan aset atau kode game berhak cipta.
