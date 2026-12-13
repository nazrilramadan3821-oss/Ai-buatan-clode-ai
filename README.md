# NovaMind

Aplikasi Android chat AI, ditulis dari nol dengan Kotlin + Jetpack Compose. Tanpa library jaringan pihak ketiga: langsung memanggil Anthropic Messages API.

## Fitur
- Chat dengan Claude, riwayat tersimpan di perangkat
- UI gelap dengan aksen gradien, saran pertanyaan, indikator "berpikir"
- Pengaturan: API key, model, dan kepribadian (system prompt)
- Teks balasan bisa diseleksi dan disalin

## Cara dapat APK
1. Push ke branch `main` (atau jalankan workflow **Build APK** manual dari tab Actions).
2. Buka tab **Releases**, unduh `NovaMind.apk`, pasang di HP (izinkan "install dari sumber tidak dikenal").
3. Buka app, ketuk ikon gerigi, isi API key dari console.anthropic.com.

## Build lokal
Butuh JDK 17, Android SDK 34, dan Gradle 8.9:

```
gradle assembleDebug
```

## Struktur
- `data/ClaudeClient.kt`: panggilan API
- `data/Prefs.kt`: penyimpanan key, pengaturan, riwayat
- `ChatViewModel.kt`: state dan logika kirim pesan
- `ui/`: tema dan layar chat
