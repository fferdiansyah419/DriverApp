# Driver Assistant (Android)

Starter project Android native menggunakan Kotlin + Jetpack Compose.

## Fitur pada versi awal
- Dashboard modern dark mode.
- Mode ShopeeFood dan Paket.
- Membuka pencarian area dan navigasi melalui Google Maps.
- Daftar titik favorit lokal (sementara hanya selama aplikasi berjalan; penyimpanan permanen menyusul).
- Meminta izin lokasi dan menampilkan lokasi terakhir yang tersedia.

## Batasan versi awal
- Tidak terhubung ke API internal Shopee dan tidak membaca jumlah order.
- Tidak memalsukan lokasi untuk mengelabui aplikasi pihak ketiga.
- Titik potensial adalah pencarian area umum, bukan prediksi order real-time.
- Simpan titik belum persisten dan perlu ditambah database lokal pada iterasi berikutnya.

## Build
Buka folder ini di Android Studio versi yang mendukung Android Gradle Plugin 8.10.1, pasang Android SDK 36, lalu pilih **Build > Build APK(s)**.
Target SDK 36 (Android 16 API level); aplikasi kompatibel dengan Android yang lebih baru, termasuk Android 17, sepanjang perangkat mendukungnya.
