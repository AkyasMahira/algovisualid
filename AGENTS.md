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
- `PENJELASAN.md` sudah ditulis ulang (Minggu 1-4). Kalau kode berubah, perbarui juga dokumen itu; jika berbeda, sumber kebenaran tetap kode di `src/`.

## Arsitektur (pola yang HARUS diikuti)
Prinsip: **algoritma dipisah dari tampilan, seperti merekam lalu memutar ulang video.**
- `Step.java`: data satu langkah (`String[] data`, agar bisa angka maupun teks, indeks yang disorot `a`/`b`, `swapped`, `sortedFrom` untuk area terurut **kanan** (Bubble), `sortedTo` untuk area terurut **kiri** (Selection/Insertion), `text` penjelasan).
- `BubbleSort.java`: contoh pola. `static Step[] generate(String[] input)` menjalankan algoritma sekali, mencatat tiap langkah ke array `Step[]` berukuran tetap yang **dialokasikan sekali** dengan rumus `n*(n-1)/2 + 2` (awal + perbandingan + selesai), lalu diisi via `count++`. Algoritma baru punya jumlah langkah berbeda, jadi **hitung ulang rumusnya** — kalau meleset, `ArrayIndexOutOfBoundsException`.
- `SelectionSort.java` / `InsertionSort.java`: pola sama, tetapi jumlah penukaran/geseran bergantung data. Keduanya mengalokasikan ukuran **maksimum** `n*(n-1)/2 + (n-1) + 2`, mengisi via `count++`, lalu **memotong** ke `count` dengan `System.arraycopy` sebelum dikembalikan. Jadi di sini panjang array = `count`, bukan rumus mentah.
- `Helper.java`: `cekInput` (mengembalikan pesan error atau `null`; pemisah wajib koma, 2-15 data, maksimal 8 karakter per data), `parseInput` (`split`, `trim`), `bandingkan` (angka sebagai angka, angka sebelum teks, teks berdasarkan abjad tanpa peduli huruf besar/kecil), dan penyusun teks penjelasan.
- `SortingPanel.java`: GUI (input, tombol Mulai/Next Step/Auto Play, bar, label penjelasan) yang hanya **memutar ulang** `Step[]`.
- `Main.java`: `JFrame` + `CardLayout` (menu dan aplikasi) + `JTabbedPane`, satu tab per modul.

Algoritma baru = class baru dengan `generate()` yang mengembalikan `Step[]`. Jangan campur logika algoritma ke dalam kode GUI. Jika `Step` perlu field tambahan (misal `low`, `mid`, `high` untuk Binary Search), tambahkan dengan tetap sederhana.

## Status
Selesai (Minggu 1-4):
- Sorting: Bubble, Selection, Insertion (`generate()` + `Helper.bandingkan()`), dropdown algoritma, panel teori, pemilih kecepatan Auto Play, menu pembuka (`MenuPanel`).
- Searching: `LinearSearch.java` + `BinarySearch.java` menghasilkan `SearchStep[]` (class terpisah dari `Step`, berisi `low`/`mid`/`high`/`found`). Binary Search mengurutkan data dulu lewat `Helper.urutkan()`. GUI: `SearchingPanel`.
- Stack/Queue: `StackQueuePanel`, manual dari array kapasitas 8 (Stack: `isi`+`top`; Queue melingkar: `isi`+`depan`+`jumlah`), pesan overflow/underflow.
- Mode Bandingkan: `BandingkanPanel` + `BarPanel` (dua algoritma sorting berdampingan, statistik perbandingan dan tukar/geser lewat `Helper.hitungPerbandingan`/`hitungPenukaran`).
- Mode Kuis: `Kuis` (pembuat soal), `Soal`, `KuisPanel`. Lihat spesifikasi di bawah.
- Font global 18 pt lewat `Main.perbesarFont()` (konstanta `UKURAN_FONT`), jendela 1200x700.
- Tampilan tema C (cerah): semua warna ada di `Tema.java` (jangan menulis `new Color(...)` langsung di panel; pakai konstanta `Tema`), tombol diwarnai lewat `Tema.tombol()`. `BarPanel` punya legenda, nilai, indeks, dan penanda posisi (`j`, `j+1`, `min`, `i`). Stack digambar vertikal, Queue mendatar. Kuis: tombol jawaban berwarna hijau/merah, progress bar, skor akhir besar.
- Disederhanakan untuk pemula: tanpa lambda (semua panel `implements ActionListener` + satu `actionPerformed` dengan `e.getSource()`), tanpa inner class (`BarPanel`, `SearchCanvas`, `StackQueueCanvas` di file sendiri), tanpa `Runnable`, ternary `? :`, dan `try/catch` (`Helper.isAngka` memakai loop `charAt`).

## Yang harus dikerjakan
Semua fitur di timeline sudah ada. Sisa: uji GUI manual, rapikan tampilan, dan cek tombol berwarna di macOS asli (tombol Swing bawaan Mac kadang mengabaikan `setBackground`), dan konfirmasi aturan dosen soal generics `JComboBox<String>` (7 tempat di 4 panel; jika dilarang, buang `<String>` dan `<>`).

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
- Jika ada aturan dosen yang belum jelas (misalnya generics `JComboBox<String>`), tandai sebagai pertanyaan, jangan asumsikan. Jangan memperkenalkan lagi lambda, inner/anonymous class, ternary, atau `try/catch`.
- Selalu compile dan uji logika sebelum menyerahkan kode. Batasi input maksimal sekitar 15 angka agar tampilan jelas.

## Di luar scope
Akun/login, database, jaringan, algoritma selain yang tercantum, dan simpan/muat riwayat. Jangan ditambah tanpa diminta.
