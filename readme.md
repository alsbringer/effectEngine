EffectEngine: Evaluasi Task Granularity dan Optimasi Adaptif pada Real-Time Software Rendering

• Nama: Muhammad Khadafi
• NIM: 09021282429064
• Mata Kuliah: Metodologi Penelitian (Teknik Informatika, Universitas Sriwijaya — 2026)
• Repositori: https://github.com/alsbringer/effectEngine

1. Ringkasan dan Kontribusi Riset

1.1 Masalah yang Diteliti

Simulasi fisika interaktif berbasis grafika—seperti perambatan gelombang dua dimensi dan dinamika jutaan atau puluhan ribu partikel—menuntut komputasi matematis berulang di tiap frame. Tanpa bantuan akselerasi GPU, pemrosesan berurutan pada satu jalur eksekusi (single-thread) memicu lonjakan latensi yang membuat tampilan pratinjau (preview) patah-patah.

1.2 Kebaruan dan Desain Eksperimen

Studi ini menguji pembagian tugas paralel serta teknik aproksimasi adaptif pada lingkungan Java SE murni dengan tiga prinsip utama:
• Portabilitas Penuh (Zero-Dependency): Seluruh mesin render dibangun memakai pustaka bawaan Java (java.util.concurrent, java.awt, javax.swing). Beban uji dibangkitkan langsung di memori tanpa memerlukan driver grafis khusus maupun berkas dataset eksternal.
• Isolasi Pengukuran (Apple-to-Apple): Semua strategi mengeksekusi kontrak antarmuka Renderer yang sama. Saat pengujian berjalan, animasi pratinjau dijeda otomatis agar tidak mencuri siklus CPU.
• Analisis Kompromi Kualitas dan Kecepatan: Membandingkan metode paralel presisi penuh dengan strategi adaptive skipping untuk melihat batas efisiensi multi-core (Hukum Amdahl) serta dampaknya terhadap visual.

1.3 Empat Arsitektur yang Dibandingkan (package parallel)

1. SerialRenderer (Acuan Dasar): Menjalankan tugas berurutan pada satu thread (1.00x).
2. ParallelRenderer (Static Partitioning): Membagi rentang indeks sama rata ke sejumlah worker thread memakai FixedThreadPool sesuai jumlah inti logis prosesor.
3. WorkStealingRenderer (Dynamic Load-Balancing): Memecah beban menjadi potongan kecil (micro-chunks) berbasis ForkJoinPool agar thread yang menganggur dapat mengambil sisa antrean thread lain.
4. AdaptiveCachedRenderer (Adaptive Skipping): Memproses seluruh beban secara penuh saat ringan, dan beralih ke lompatan iterasi (step-2 skipping) ketika waktu komputasi melewati ambang batas (threshold) demi menjaga kelancaran FPS.

5. Panduan Menjalankan dan Membaca Hasil

2.1 Cara Eksekusi

Pastikan JDK 11 ke atas sudah terpasang pada sistem Anda:
• Windows (Antarmuka Grafis): Klik ganda berkas run.bat untuk mengompilasi src/ dan membuka aplikasi.
• Windows (Pengujian Konsol): Klik ganda berkas run_benchmark.bat untuk menjalankan seluruh skenario uji otomatis dan menyimpan hasil ke benchmark_cli_results.csv.
• Melalui IDE: Buka folder proyek dan jalankan metode main pada src/Main.java.
• Linux / macOS:bash
mkdir -p out && javac -d out $(find src -name "\*.java") && java -cp out Main
Gunakan kode dengan hati-hati.

2.2 Langkah Evaluasi dan Interpretasi Metrik

A. Tab LIVE PREVIEW (Pengamatan Visual)

• Atur jenis simulasi (Wave atau Particle) serta parameter beban pada panel kiri.
• Gunakan empat pilihan tombol di bagian bawah kanvas untuk mengganti arsitektur renderer secara langsung dan membandingkan waktu render (ms), estimasi FPS, serta jejak visualnya.

B. Tab BENCHMARK & ANALYSIS (Pengukuran Otomatis)

• Buka tab BENCHMARK & ANALYSIS di kanan atas untuk melihat jumlah Logical CPU Cores dan kapasitas Max JVM Heap perangkat Anda.
• Tekan Start Analysis untuk menjalankan pemanasan JVM (15 frame) diikuti pengukuran 40 frame pada tiga beban uji (Light Particle 10K, Heavy Particle 120K, dan Wave Grid 800x450).
• Arti Kolom Tabel:
• Avg Render (ms): Rata-rata waktu komputasi per frame (semakin kecil semakin cepat).
• Speedup (x): Rasio percepatan dibanding eksekusi serial (Waktu Serial / Waktu Metode).
• Efficiency (%): Efektivitas penggunaan inti prosesor ((Speedup / Jumlah Core) × 100%). Nilai di atas 100% pada mode Adaptive terjadi karena pengurangan total operasi per frame.
• Gunakan tombol Export Results to CSV untuk mengunduh tabel hasil, atau jalankan bench.Benchmark untuk menguji kecepatan ekspor massal 100 frame PNG.
