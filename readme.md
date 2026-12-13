Optimasi Performa Real-Time Preview pada Rendering Efek Visual Menggunakan Static Partitioning, Work-Stealing, dan Adaptive Skipping

Nama: Muhammad Khadafi
NIM: 09021282429064
Mata Kuliah: Metodologi Penelitian
Program Studi: Teknik Informatika, Fakultas Ilmu Komputer, Universitas Sriwijaya (2026)
Repositori GitHub: https://github.com/alsbringer/effectEngine.git

1. Deskripsi dan Kebaruan Penelitian

    1.1 Latar Belakang Masalah
    Pemrosesan grafis dan simulasi multimedia real-time seperti perambatan gelombang 2D dan dinamika sistem partikel—memerlukan perhitungan matematis berulang pada ribuan hingga ratusan ribu elemen di setiap frame. Pada lingkungan komputasi yang tidak menggunakan akselerasi GPU (CPU-bound), eksekusi sekuensial (single-thread) menyebabkan lonjakan waktu komputasi (latency) yang menurunkan frame rate secara drastis.

    1.2 Tujuan dan Kebaruan (Novelty)
    Penelitian eksperimental ini mengevaluasi efektivitas pembagian beban kerja paralel dan teknik komputasi adaptif pada jalur CPU Software Rendering. Kebaruan dan kontribusi dari rancangan sistem ini mencakup tiga aspek utama: - Reproduksibilitas Tanpa Dependensi (Zero-Dependency & Hardware-Agnostic): Sistem dibangun sepenuhnya menggunakan pustaka standar Java SE (java.util.concurrent, java.awt, javax.swing) tanpa memerlukan pustaka eksternal, driver GPU spesifik, maupun dataset dari luar. Seluruh beban pengujian dibangkitkan secara prosedural di memori (synthetic workload), sehingga eksperimen bersifat portabel dan dapat dijalankan langsung di berbagai lingkungan sistem operasi maupun spesifikasi perangkat keras. - Komparasi Terisolasi Berbasis Kontrak Tunggal (Apple-to-Apple): Keempat metode rendering mengimplementasikan antarmuka Renderer yang identik. Saat pengujian berlangsung, sistem otomatis menjeda animasi pratinjau guna mencegah interferensi thread latar belakang dan menjamin validitas pengukuran. - Analisis Quality-vs-Performance Trade-Off: Mengukur secara kuantitatif batasan efisiensi multi-core sesuai Hukum Amdahl dengan membandingkan metode paralel presisi penuh (lossless) terhadap metode aproksimasi berbasis ambang batas waktu render (adaptive skipping).

    1.3 Arsitektur Metode yang Diuji (package parallel) 1. SerialRenderer (Baseline): Eksekusi berurutan pada 1 thread sebagai titik acuan dasar (1.00x). 2. ParallelRenderer (Static Partitioning): Pembagian rentang kerja sama rata menggunakan FixedThreadPool sesuai jumlah logical CPU cores yang terdeteksi. 3. WorkStealingRenderer (Dynamic Load-Balancing): Dekomposisi tugas menjadi potongan berbutir halus (micro-chunks) berbasis ForkJoinPool dan RecursiveAction untuk menyeimbangkan beban antar-thread secara dinamis. 4. AdaptiveCachedRenderer (Adaptive Threshold Skipping): Optimasi adaptif yang memproses 100% beban saat waktu render ringan, dan otomatis mengurangi iterasi komputasi (step-2 skipping) ketika beban melewati ambang batas (threshold) guna mempertahankan frame rate tinggi dengan kompromi aproksimasi visual (interlacing / motion trail).

2. Panduan Eksekusi dan Evaluasi Hasil

    2.1 Cara Menjalankan Aplikasi
    Pastikan Java Development Kit (JDK) versi 11 atau lebih baru telah terpasang pada perangkat. - Windows: Klik ganda berkas `run.bat`. Skrip akan mengompilasi seluruh kode sumber di direktori src/ ke dalam folder out/ dan langsung membuka antarmuka aplikasi. Klik ganda berkas `run_benchmark.bat` untuk menjalankan seluruh skenario pengujian tanpa membuka antarmuka grafis. Hasil pengukuran akan dicetak langsung di konsol dan otomatis disimpan ke berkas `benchmark_cli_results.csv` - Melalui IDE (NetBeans / IntelliJ IDEA / VS Code): Buka direktori proyek ini, lalu jalankan metode main pada berkas `src/Main.java`. - Linux / macOS (Terminal):bash
    `mkdir -p out && javac -d out $(find src -name "*.java") && java -cp out Main`

    2.2 Langkah Pengujian dan Interpretasi Metrik
    Antarmuka sebelah kanan menyediakan dua panel navigasi utama untuk mengamati perilaku sistem: 1. Tab LIVE PREVIEW (Observasi Visual & Telemetri Real-Time)
    • Gunakan panel kontrol di sisi kiri untuk memilih jenis simulasi (Wave atau Particle) dan menyesuaikan parameter beban kerja.
    • Pilih salah satu dari empat tombol radio di bagian bawah kanvas untuk mengganti arsitektur renderer secara langsung.
    • Bilah telemetri di bagian atas kanvas menampilkan waktu komputasi murni per frame (Render ms) dan estimasi kecepatan (Est. FPS), sekaligus memperlihatkan perbedaan visual antara metode presisi penuh (Static Parallel / Work-Stealing) dan metode aproksimasi (Adaptive Cache). 2. Tab BENCHMARK & ANALYSIS (Pengujian Kuantitatif Otomatis)
    • Klik tab BENCHMARK & ANALYSIS di bagian kanan atas untuk melihat informasi spesifikasi perangkat keras yang terdeteksi (Logical CPU Cores dan Max JVM Heap).
    • Klik tombol Start Analysis. Sistem akan mengunci tab pratinjau, melakukan pemanasan JVM (JVM Warm-up sebanyak 15 frame), lalu menghitung rata-rata waktu render dari 40 frame pada tiga skenario beban kerja (Light Particle 10K, Heavy Particle 120K, dan Wave Grid 800x450).
    • Interpretasi Tabel Evaluasi:
    • Avg Render (ms): Rata-rata waktu komputasi per frame dalam milidetik (nilai lebih kecil menunjukkan eksekusi lebih cepat).
    • Speedup (x): Rasio percepatan relatif terhadap baseline sekuensial (Waktu Serial / Waktu Metode). Metrik relatif ini tetap konsisten untuk mengevaluasi skalabilitas algoritma meskipun dijalankan pada prosesor dengan spesifikasi berbeda.
    • Efficiency (%): Efektivitas pemanfaatan inti prosesor ((Speedup / Jumlah Core) × 100%). Pada metode Adaptive Cache, nilai efisiensi dapat melampaui 100% (super-linear speedup) akibat pengurangan jumlah operasi komputasi per frame, bukan semata-mata penambahan core fisik.
    • Kesimpulan Otomatis & Ekspor Data: Panel Auto-Insight di bagian bawah akan merangkum metode tercepat untuk setiap skenario. Seluruh data tabel dapat diunduh ke dalam berkas .csv melalui tombol Export Results to CSV. 3. Pengujian Mode Konsol & Batch Asset Export (`bench.Benchmark`)
    Selain melalui antarmuka grafis, pengujian dapat dijalankan melalui `run_benchmark.bat` (atau menjalankan `src/bench/Benchmark.java`).
    Mode ini mengeksekusi ketiga skenario real-time rendering serta menghasilkan berkas laporan `benchmark_cli_results.csv` secara otomatis.
