# AGENTS.md - AlgoVisual ID

Panduan untuk AI agent yang membantu melanjutkan project ini. Baca seluruhnya sebelum menulis kode.

## Konteks
- Project mata kuliah **Basic Programming (ALP)**, Informatika UC Surabaya, TA 2026/2027 Ganjil. Tim 2 orang.
- **AlgoVisual ID**: aplikasi desktop Java (Swing) yang memvisualisasikan algoritma dengan penjelasan langkah berbahasa Indonesia dan mode kuis. Tema SDG 4 (Quality Education).
- Target: nilai A. Kode akan **ditanyakan dosen**, jadi harus mudah dipahami dan dijelaskan oleh mahasiswa pemula.

## ATURAN KERAS (jangan dilanggar)
1. **Dilarang** memakai `ArrayList`, `List`, `LinkedList`, `Stack`, `Queue`, `HashMap`, `Collections`, dan collection framework lain. Gunakan **array biasa** (`int[]`, `Step[]`, `String[]`). Stack/Queue dibuat **manual dari array** (`int[] isi`, `int top` / `int depan, belakang, jumlah`).
2. Hanya konsep dasar: variable, string function, conditional, looping, array, method. Hindari stream, generics, interface/abstract class rumit, `record`, `var`.
3. Jangan menambah library eksternal. Hanya JDK (Swing/AWT).
4. Kode sederhana lebih penting daripada "canggih". Jangan over-engineer.
5. Komentar **Bahasa Indonesia**, singkat, menjelaskan *kenapa*. Nama variabel boleh Indonesia atau Inggris, tapi konsisten.

## Build & verifikasi
```
cd src
javac *.java
java Main
```
- **Tidak ada build tool / test framework / CI.** Jangan tambahkan Maven, Gradle, atau JUnit. Verifikasi = `javac` sukses + jalankan GUI manual.
- **Tanpa `package`.** Semua class ada di *default package*, di `src/`. Jangan menambah `package ...;`.
- Aplikasi butuh layar (Swing). "Test" di headless/CI tidak jalan; uji dengan membuka jendela.
- Target JDK 21 (teruji `javac 21`). Hanya butuh JDK, tanpa dependency.
- File `.class` diabaikan lewat `.gitignore` (jangan commit hasil kompilasi).
- `PENJELASAN.md` **usang** (masih menjelaskan versi `int[]` + jeda 600 ms). Sumber kebenaran adalah kode di `src/`, bukan dokumen itu.

## Arsitektur (pola yang HARUS diikuti)
Prinsip: **algoritma dipisah dari tampilan, seperti merekam lalu memutar ulang video.**
- `Step.java`: data satu langkah (`String[] data`, agar bisa angka maupun teks, indeks yang disorot `a`/`b`, `swapped`, `sortedFrom` untuk area terurut **kanan** (Bubble), `sortedTo` untuk area terurut **kiri** (Selection/Insertion), `text` penjelasan).
- `BubbleSort.java`: contoh pola. `static Step[] generate(String[] input)` menjalankan algoritma sekali, mencatat tiap langkah ke array `Step[]` berukuran tetap yang **dialokasikan sekali** dengan rumus `n*(n-1)/2 + 2` (awal + perbandingan + selesai), lalu diisi via `count++`. Algoritma baru punya jumlah langkah berbeda, jadi **hitung ulang rumusnya** — kalau meleset, `ArrayIndexOutOfBoundsException`. (Pola lama memakai `push` + doubling; lihat `PENJELASAN.md`, tapi ingat dokumen itu usang.)
- `SelectionSort.java` / `InsertionSort.java`: pola sama, tetapi jumlah penukaran/geseran bergantung data. Keduanya mengalokasikan ukuran **maksimum** `n*(n-1)/2 + (n-1) + 2`, mengisi via `count++`, lalu **memotong** ke `count` dengan `System.arraycopy` sebelum dikembalikan. Jadi di sini panjang array = `count`, bukan rumus mentah.
- `Helper.java`: `cekInput` (mengembalikan pesan error atau `null`; pemisah wajib koma, 2-15 data, maksimal 8 karakter per data), `parseInput` (`split`, `trim`), `bandingkan` (angka sebagai angka, angka sebelum teks, teks berdasarkan abjad tanpa peduli huruf besar/kecil), dan penyusun teks penjelasan.
- `SortingPanel.java`: GUI (input, tombol Mulai/Next Step/Auto Play, bar, label penjelasan) yang hanya **memutar ulang** `Step[]`.
- `Main.java`: `JFrame` + `JTabbedPane`, satu tab per modul.

Algoritma baru = class baru dengan `generate()` yang mengembalikan `Step[]`. Jangan campur logika algoritma ke dalam kode GUI. Jika `Step` perlu field tambahan (misal `low`, `mid`, `high` untuk Binary Search), tambahkan dengan tetap sederhana.

## Status
Selesai:
- Bubble Sort lengkap: input angka **atau teks**, validasi dengan pesan error spesifik (pemisah harus koma), visualisasi **direset** saat input invalid, Auto Play 1500 ms per langkah (konstanta `JEDA_AUTO`), tinggi bar berdasarkan urutan nilai.
- Kerangka jendela dengan tab.
- Minggu 2 (Sorting) selesai: `SelectionSort.java` + `InsertionSort.java` (pola `generate()` + `Helper.bandingkan()`, area terurut kiri via `Step.sortedTo`), dropdown `JComboBox` algoritma di `SortingPanel`, dan teks penjelasan khusus tiap algoritma di `Helper`.

## Yang harus dikerjakan (urut prioritas, sesuai timeline proposal)
**Minggu 3:** Searching dan Stack/Queue
- Tab Searching: Linear dan Binary Search. Binary Search wajib data terurut (urutkan dulu atau beri peringatan). Sorot `low`, `mid`, `high`, tampilkan jumlah langkah.
- Tab Stack/Queue: push/pop dan enqueue/dequeue, **manual dengan array** (kapasitas tetap, tangani penuh/kosong dengan pesan).

**Minggu 4:** Mode Bandingkan, Kuis, integrasi
- Mode Bandingkan: dua algoritma berdampingan pada data yang sama, tampilkan jumlah langkah dan perbandingan. (Opsional/dipangkas jika waktu mepet.)
- Mode Kuis: lihat spesifikasi di bawah.
- Gabungkan semua modul, uji, rapikan tampilan.

## Spesifikasi Mode Kuis
- Soal pilihan ganda "tebak langkah berikutnya" dari 3 modul (Sorting, Searching, Stack/Queue), **5 soal per sesi**, +10 poin per jawaban benar, skor akhir di akhir sesi.
- Data soal dibuat acak. **Jawaban benar diambil dari hasil algoritma itu sendiri** (misal `Step.swapped` pada langkah berikutnya), bukan ditulis manual, supaya konsisten dengan animasi.
- Setiap jawaban (benar atau salah) menampilkan **penjelasan alasannya**, karena tujuan kuis adalah belajar (SDG 4), bukan sekadar menilai. Contoh: "Ditukar, karena 5 lebih besar dari 3."
- Pengecekan jawaban memakai `equals()`; teks umpan balik disusun dengan string.

## Pemenuhan rubrik (jangan sampai hilang)
Aplikasi harus tetap memakai: **variable, string function (`split`, `trim`, `parseInt`, `equals`, `substring`), conditional, looping, array, method**, plus fitur di luar materi kelas (GUI Swing, animasi `Timer`, kuis). Pastikan string function benar-benar terpakai (parsing input dan penyusunan teks penjelasan).

## Gaya kerja untuk agent
- Kerjakan **satu modul per permintaan**. Jangan menulis ulang seluruh project.
- Setelah menulis kode, **jelaskan singkat per method** dalam Bahasa Indonesia agar mahasiswa bisa mempelajarinya. Pengguna harus paham kodenya sebelum dikumpulkan.
- Sebelum mengubah struktur yang sudah ada (`Step`, pola `generate()`), tanyakan dulu.
- Jika ada aturan dosen yang belum jelas (misalnya lambda atau inner class, yang saat ini dipakai di `SortingPanel`), tandai sebagai pertanyaan, jangan asumsikan.
- Selalu compile dan uji logika sebelum menyerahkan kode. Batasi input maksimal sekitar 15 angka agar tampilan jelas.

## Di luar scope
Akun/login, database, jaringan, algoritma selain yang tercantum, dan simpan/muat riwayat. Jangan ditambah tanpa diminta.
