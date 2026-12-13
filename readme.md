# Optimasi Performa Real-Time Preview pada Rendering Efek Visual Menggunakan Static Partitioning, Work-Stealing, dan Adaptive Skipping

- **Penulis:** Muhammad Khadafi
- **NIM:** 09021282429064
- **Mata Kuliah:** Metodologi Penelitian
- **Program Studi:** Teknik Informatika, Fakultas Ilmu Komputer, Universitas Sriwijaya (2026)
- **Repositori GitHub:** [alsbringer/effectEngine](https://github.com/alsbringer/effectEngine.git)

---

## 1. Deskripsi dan Kebaruan Penelitian

### 1.1 Latar Belakang Masalah

Pemrosesan grafis dan simulasi multimedia _real-time_—seperti perambatan gelombang 2D dan dinamika sistem partikel—memerlukan perhitungan matematis berulang pada ribuan hingga ratusan ribu elemen di setiap _frame_. Pada lingkungan komputasi yang tidak menggunakan akselerasi GPU (_CPU-bound_), eksekusi sekuensial (_single-thread_) menyebabkan lonjakan waktu komputasi (_latency_) yang menurunkan _frame rate_ secara drastis.

### 1.2 Tujuan dan Kebaruan (Novelty)

Penelitian eksperimental ini mengevaluasi efektivitas pembagian beban kerja paralel dan teknik komputasi adaptif pada jalur _CPU Software Rendering_. Kebaruan dan kontribusi dari rancangan sistem ini mencakup tiga aspek utama:

- **Reproduksibilitas Tanpa Dependensi (_Zero-Dependency & Hardware-Agnostic_):** Sistem dibangun sepenuhnya menggunakan pustaka standar Java SE (`java.util.concurrent`, `java.awt`, `javax.swing`) tanpa memerlukan pustaka eksternal, _driver_ GPU spesifik, maupun _dataset_ dari luar. Seluruh beban pengujian dibangkitkan secara prosedural di memori (_synthetic workload_), sehingga eksperimen bersifat portabel dan dapat dijalankan langsung di berbagai sistem operasi maupun spesifikasi perangkat keras.
- **Komparasi Terisolasi Berbasis Kontrak Tunggal (_Apple-to-Apple_):** Keempat metode rendering mengimplementasikan antarmuka `Renderer` yang identik. Saat pengujian berlangsung, sistem otomatis menjeda animasi pratinjau guna mencegah interferensi _thread_ latar belakang dan menjamin validitas pengukuran.
- **Analisis _Quality-vs-Performance Trade-Off_:** Mengukur secara kuantitatif batasan efisiensi _multi-core_ sesuai Hukum Amdahl dengan membandingkan metode paralel presisi penuh (_lossless_) terhadap metode aproksimasi berbasis ambang batas waktu render (_adaptive skipping_).

### 1.3 Arsitektur Metode yang Diuji (`package parallel`)

1. **`SerialRenderer` (_Baseline_):** Eksekusi berurutan pada 1 _thread_ sebagai titik acuan dasar (`1.00x`).
2. **`ParallelRenderer` (_Static Partitioning_):** Pembagian rentang kerja sama rata menggunakan `FixedThreadPool` sesuai jumlah _logical CPU cores_ yang terdeteksi.
3. **`WorkStealingRenderer` (_Dynamic Load-Balancing_):** Dekomposisi tugas menjadi potongan berbutir halus (_micro-chunks_) berbasis `ForkJoinPool` dan `RecursiveAction` untuk menyeimbangkan beban antar-_thread_ secara dinamis.
4. **`AdaptiveCachedRenderer` (_Adaptive Threshold Skipping_):** Optimasi adaptif yang memproses 100% beban saat waktu render ringan, dan otomatis mengurangi iterasi komputasi (_step-2 skipping_) ketika beban melewati ambang batas (_threshold_) guna mempertahankan _frame rate_ tinggi dengan kompromi aproksimasi visual (_interlacing / motion trail_).

---

## 2. Panduan Eksekusi dan Evaluasi Hasil

### 2.1 Cara Menjalankan Aplikasi

Pastikan **Java Development Kit (JDK) versi 11 atau lebih baru** telah terpasang pada perangkat Anda.

- **Windows (Antarmuka Grafis):**  
  Klik ganda berkas `run.bat`. Skrip akan mengompilasi seluruh kode sumber di direktori `src/` ke dalam folder `out/` dan langsung membuka antarmuka aplikasi.
- **Windows (Pengujian Konsol):**  
  Klik ganda berkas `run_benchmark.bat` untuk menjalankan seluruh skenario pengujian tanpa membuka antarmuka grafis. Hasil pengukuran akan dicetak langsung di konsol dan otomatis disimpan ke berkas `benchmark_cli_results.csv`.
- **Melalui IDE (NetBeans / IntelliJ IDEA / VS Code):**  
  Buka direktori proyek ini, lalu jalankan metode `main` pada berkas `src/Main.java`.
- **Linux / macOS (Terminal):**
    ```bash
    mkdir -p out && javac -d out \$(find src -name "*.java") && java -cp out Main
    ```

### 2.2 Langkah Pengujian dan Interpretasi Metrik

Antarmuka sebelah kanan menyediakan dua panel navigasi utama untuk mengamati perilaku sistem:

#### A. Tab `LIVE PREVIEW` (Observasi Visual & Telemetri Real-Time)

- Gunakan panel kontrol di sisi kiri untuk memilih jenis simulasi (**Wave** atau **Particle**) dan menyesuaikan parameter beban kerja.
- Pilih salah satu dari empat tombol radio di bagian bawah kanvas untuk mengganti arsitektur _renderer_ secara langsung.
- Bilah telemetri di bagian atas kanvas menampilkan waktu komputasi murni per _frame_ (`Render ms`) dan estimasi kecepatan (`Est. FPS`), sekaligus memperlihatkan perbedaan visual antara metode presisi penuh (_Static Parallel / Work-Stealing_) dan metode aproksimasi (_Adaptive Cache_).

#### B. Tab `BENCHMARK & ANALYSIS` (Pengujian Kuantitatif Otomatis)

- Klik tab **BENCHMARK & ANALYSIS** di bagian kanan atas untuk melihat informasi spesifikasi perangkat keras yang terdeteksi (_Logical CPU Cores_ dan _Max JVM Heap_).
- Klik tombol **Start Analysis**. Sistem akan mengunci tab pratinjau, melakukan pemanasan JVM (_JVM Warm-up_ sebanyak 15 _frame_), lalu menghitung rata-rata waktu render dari 40 _frame_ pada tiga skenario beban kerja (**Light Particle 10K**, **Heavy Particle 120K**, dan **Wave Grid 800x450**).

**Interpretasi Tabel Evaluasi:**

| Metrik                | Keterangan                                                                                                                                                                                                                                                                |
| :-------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **`Avg Render (ms)`** | Rata-rata waktu komputasi per _frame_ dalam milidetik (nilai lebih kecil menunjukkan eksekusi lebih cepat).                                                                                                                                                               |
| **`Speedup (x)`**     | Rasio percepatan relatif terhadap _baseline_ sekuensial (`Waktu Serial / Waktu Metode`). Metrik relatif ini tetap konsisten untuk mengevaluasi skalabilitas algoritma meskipun dijalankan pada prosesor dengan spesifikasi berbeda.                                       |
| **`Efficiency (%)`**  | Efektivitas pemanfaatan inti prosesor (`(Speedup / Jumlah Core) × 100%`). Pada metode _Adaptive Cache_, nilai efisiensi dapat melampaui 100% (_super-linear speedup_) akibat pengurangan jumlah operasi komputasi per _frame_, bukan semata-mata penambahan _core_ fisik. |

- **Kesimpulan Otomatis & Ekspor Data:** Panel _Auto-Insight_ di bagian bawah akan merangkum metode tercepat untuk setiap skenario. Seluruh data tabel dapat diunduh ke dalam berkas `.csv` melalui tombol **Export Results to CSV**.

---

## 3. Pengujian Mode Konsol & Batch Asset Export (`bench.Benchmark`)

Selain melalui antarmuka grafis, pengujian dapat dijalankan melalui `run_benchmark.bat` (atau menjalankan `src/bench/Benchmark.java`). Mode ini mengeksekusi ketiga skenario _real-time rendering_ serta menghasilkan berkas laporan `benchmark_cli_results.csv` secara otomatis.
