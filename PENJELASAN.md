# Penjelasan Kode - AlgoVisual ID

Dokumen ini menjelaskan isi project dari dasar. Tujuannya supaya kamu bisa menjelaskan kodenya sendiri saat ditanya dosen. Sumber kebenaran tetap kode di `src/`; kalau ada beda, ikuti kodenya.

## Gambaran Besar

Aplikasi **desktop** (bukan web) berbasis Java dan **Swing** yang memvisualisasikan algoritma langkah demi langkah dengan penjelasan Bahasa Indonesia. Ada lima tab:

| Tab | Isi |
|---|---|
| **Sorting** | Bubble, Selection, Insertion Sort (input angka **atau teks**) |
| **Searching** | Linear Search dan Binary Search |
| **Stack/Queue** | push/pop dan enqueue/dequeue, dibuat manual dari array |
| **Bandingkan** | dua algoritma sorting berdampingan pada data yang sama |
| **Kuis** | 5 soal "tebak langkah berikutnya", +10 poin per jawaban benar |

Alur umum: buka aplikasi → menu pembuka → **Mulai** → pilih tab → isi data → **Mulai** (animasi otomatis) → **Next Step** untuk maju manual, **Auto Play/Pause** untuk menjalankan atau menghentikan animasi.

### Prinsip utama: "merekam lalu memutar ulang video"

Algoritma **tidak** dijalankan sambil menggambar. Algoritma dijalankan **sekali** di belakang layar oleh method `generate()`, dan setiap langkahnya dicatat ke dalam array. Tampilan (GUI) hanya **memutar ulang** array itu langkah demi langkah. Hasilnya, logika algoritma terpisah dari tampilan, sehingga masing-masing mudah dibaca dan diubah.

### Aturan project

- **Tanpa** `ArrayList`, `List`, `Stack`, `Queue`, `HashMap`, atau collection lain. Semua memakai **array biasa** (`String[]`, `Step[]`, `SearchStep[]`). Stack dan Queue juga dibuat manual dari array.
- Hanya konsep dasar: variable, string function, conditional, looping, array, method. Tanpa library eksternal (hanya JDK).
- Semua class ada di *default package* (tanpa `package`).

### Daftar file

| File | Peran |
|---|---|
| `Main.java` | Titik masuk: jendela, perpindahan menu ↔ aplikasi, ukuran font |
| `Tema.java` | Semua warna aplikasi di satu tempat + method pewarna tombol |
| `MenuPanel.java` | Layar menu pembuka |
| `Step.java` | Data satu langkah **sorting** |
| `SearchStep.java` | Data satu langkah **searching** |
| `BubbleSort.java`, `SelectionSort.java`, `InsertionSort.java` | Algoritma sorting, mencatat langkah ke `Step[]` |
| `LinearSearch.java`, `BinarySearch.java` | Algoritma searching, mencatat langkah ke `SearchStep[]` |
| `Helper.java` | Validasi input, perbandingan, teks penjelasan, statistik |
| `SortingPanel.java` | GUI tab Sorting |
| `SearchingPanel.java` | GUI tab Searching |
| `StackQueuePanel.java` | GUI **dan** logika tab Stack/Queue |
| `BarPanel.java` | Menggambar bar untuk satu `Step` (tab Sorting dan Bandingkan) |
| `SearchCanvas.java` | Menggambar kotak-kotak tab Searching |
| `StackQueueCanvas.java` | Menggambar Stack (vertikal) dan Queue (mendatar) |
| `BandingkanPanel.java` | GUI tab Bandingkan |
| `Soal.java` | Data satu soal kuis |
| `Kuis.java` | Pembuat soal kuis |
| `KuisPanel.java` | GUI tab Kuis |

---

## 1. `Main.java` - Titik Masuk

`Main` adalah jendela itu sendiri (`extends JFrame`) dan menangani klik tombol **Menu** sendiri (`implements ActionListener`). Ia memakai **`CardLayout`** untuk berpindah antara dua layar: `"menu"` dan `"app"`.

```java
public class Main extends JFrame implements ActionListener {
    Main() {
        ...
        JTabbedPane tabs = new JTabbedPane();
tabs.addTab("Sorting", new SortingPanel());
tabs.addTab("Searching", new SearchingPanel());
tabs.addTab("Stack/Queue", new StackQueuePanel());
tabs.addTab("Bandingkan", new BandingkanPanel());
tabs.addTab("Kuis", new KuisPanel());
        ...
        wadah.add(new MenuPanel(kartu, wadah), "menu");
        menuBtn.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {
        kartu.show(wadah, "menu"); // tombol Menu diklik
    }

    public static void main(String[] args) {
        perbesarFont(UKURAN_FONT);
        new Main();
    }
}
```

- `JFrame` = jendela aplikasi (ukuran 1200 x 700).
- `CardLayout` = menumpuk beberapa panel seperti kartu; hanya satu yang terlihat, diganti dengan `show(wadah, "nama")`.
- `JTabbedPane` = komponen tab, satu tab per modul.
- `setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE)` = menutup jendela menghentikan program.
- `perbesarFont(ukuran)` = mengganti font bawaan Swing untuk tombol, label, kolom input, area teks, dropdown, dan tab. Daftar nama komponennya (`"Button.font"`, dst.) disimpan dalam array dan diproses dengan `for`. Ukurannya diatur satu konstanta, `UKURAN_FONT = 18`. Dipanggil **sebelum** komponen dibuat (`new Main()`) supaya semuanya ikut membesar.

## 1b. `Tema.java` - Warna Aplikasi

Semua warna disimpan sebagai konstanta di satu file, jadi mengganti tema cukup mengubah file ini. Setiap warna punya **peran**, dan perannya sama di semua tab:

| Konstanta | Warna | Dipakai untuk |
|---|---|---|
| `BIRU` | biru | judul, bar belum diproses, tombol Next Step |
| `ORANYE` | oranye | tombol Auto Play, aksen menu |
| `KUNING` | kuning | sedang dibandingkan / dicek |
| `MERAH` | merah | ditukar, jawaban salah, tombol Pop |
| `HIJAU` | hijau | terurut, ditemukan, jawaban benar, tombol Mulai |
| `ABU` | abu muda | dibuang dari pencarian, kotak kosong |
| `ABU_TUA` | abu tua | tombol sekunder (Menu, Reset, Keluar) |
| `KREM`, `TEKS` | krem, abu gelap | latar dan teks |

- `Tema.pasang()` mengatur latar krem dan warna teks untuk semua panel lewat `UIManager.put(...)`. Dipanggil di `main`, **sebelum** komponen dibuat.
- `Tema.tombol(tombol, warna)` mewarnai satu tombol: `setBackground`, `setForeground(Color.WHITE)`, `setOpaque(true)`, `setBorderPainted(false)`.

---

## 2. `MenuPanel.java` - Layar Menu

Menyusun judul, subjudul, tombol **Mulai**, dan tombol **Keluar** dari atas ke bawah (`BoxLayout.Y_AXIS`), dan ditaruh di tengah dengan `GridBagLayout`.

```java
MenuPanel(CardLayout kartu, JPanel wadah) { ... }

public void actionPerformed(ActionEvent e) {
    if (e.getSource() == startBtn) {
        kartu.show(wadah, "app");
    } else {
        System.exit(0);
    }
}
```

`Main` menyerahkan `kartu` dan `wadah` ke `MenuPanel` lewat constructor. Saat **Mulai** diklik, `MenuPanel` sendiri memanggil `kartu.show(wadah, "app")` untuk pindah layar. `System.exit(0)` pada tombol Keluar artinya keluar normal.

---

## 3. `Step.java` - Satu "Foto" Sorting

```java
public class Step {
    String[] data;   // salinan array (angka atau teks) pada langkah ini
    int a, b;        // indeks yang sedang dibandingkan (-1 jika tidak ada)
    boolean swapped; // apakah ditukar/digeser
    int sortedFrom;  // awal bagian terurut di KANAN (Bubble Sort)
    int sortedTo;    // akhir bagian terurut di KIRI (Selection/Insertion Sort)
    String text;     // penjelasan Bahasa Indonesia
}
```

- `data` bertipe `String[]` (bukan `int[]`) agar bisa menampung angka **maupun** teks.
- Constructor memakai `data.clone()`: **penting**, karena membuat *salinan baru*. Tanpa clone, semua `Step` menunjuk array yang sama, sehingga saat array diubah, semua langkah lama ikut berubah.
- `sortedFrom` untuk Bubble (elemen terbesar menumpuk di kanan), `sortedTo` untuk Selection/Insertion (area terurut tumbuh dari kiri; `-1` berarti belum ada).

## 4. `SearchStep.java` - Satu "Foto" Searching

Dibuat **terpisah** dari `Step` supaya `Step` milik Sorting tidak diubah.

```java
String[] data;       // salinan array
int low, mid, high;  // batas pencarian dan indeks yang dicek (-1 jika tidak dipakai)
boolean found;       // true jika target ditemukan di indeks mid
String text;         // penjelasan
```

Linear Search hanya memakai `mid` (posisi yang sedang dicek) dan mengisi `low`/`high` dengan `-1`.

---

## 5. `Helper.java` - Fungsi Bantu

### Validasi dan parsing input

- `cekInput(input)` mengembalikan **pesan error spesifik**, atau `null` jika valid. Yang diperiksa: input kosong, karakter aneh (hanya huruf, angka, minus, spasi, koma), pemisah wajib koma, 2 sampai 15 data (`MAKS_DATA`), tidak ada data kosong (koma ganda/ujung), dan tiap data maksimal 8 karakter (`MAKS_PANJANG`).
- `parseInput(input)` memecah dengan `split(",", -1)` lalu `trim()` tiap potongan, misal `"5, 3,b"` menjadi `{"5","3","b"}`.

### Perbandingan angka dan teks

```java
static int bandingkan(String x, String y)  // <0 jika x sebelum y, 0 sama, >0 x setelah y
```

- Dua angka: dibandingkan **sebagai angka** (`10` lebih besar dari `9`). `isAngka` mengeceknya huruf per huruf: boleh diawali `-`, lalu setiap karakter harus digit (`Character.isDigit`).
- Angka selalu **sebelum** teks.
- Dua teks: berdasarkan abjad tanpa peduli huruf besar/kecil (`compareToIgnoreCase`).

Semua algoritma memakai `bandingkan()` supaya angka dan teks sama-sama didukung.

### `urutkan(String[] data)`

Selection Sort sederhana yang mengurutkan array **di tempat** memakai `bandingkan()`. Dipakai untuk menyiapkan data Binary Search dan kuis.

### Statistik (tab Bandingkan)

- `hitungPenukaran(steps)` menghitung langkah yang `swapped == true`.
- `hitungPerbandingan(steps, algo)` menghitung perbandingan dari rekaman langkah (`algo`: 0=Bubble, 1=Selection, 2=Insertion). Bubble: tiap langkah dengan `a >= 0`. Selection: langkah perbandingan yang bukan penukaran. Insertion dihitung ulang karena rekamannya hanya mencatat geseran dan penyisipan: tiap geseran = 1 perbandingan, ditambah 1 perbandingan terakhir yang gagal, **kecuali** kunci sampai ke posisi 0 (tidak ada lagi elemen kiri).

### Penyusun teks

`explainCompare`, `explainSelection`, `explainSelectionSwap`, `explainInsertionShift`, dan `explainInsertionPlace` **hanya menyusun kalimat** penjelasan memakai penggabungan string. `penjelasanAlgoritma(pilihan)` mengembalikan teks teori (cara kerja, kelebihan, kekurangan) untuk panel teori: 0=Bubble, 1=Selection, 2=Insertion.

---

## 6. Algoritma Sorting

### `BubbleSort.java` (contoh pola)

```java
static Step[] generate(String[] input) {
    String[] data = input.clone();
    int n = data.length;
    Step[] steps = new Step[n * (n - 1) / 2 + 2]; // awal + perbandingan + selesai
    int count = 0;
    steps[count++] = new Step(data, -1, -1, false, n, -1, "Data awal...");
    for (int i = 0; i < n - 1; i++) {
        for (int j = 0; j < n - 1 - i; j++) {
            boolean swap = Helper.bandingkan(data[j], data[j + 1]) > 0;
            ... // tukar jika perlu, lalu catat satu Step
        }
    }
    steps[count++] = new Step(data, -1, -1, false, 0, -1, "Selesai!...");
    return steps;
}
```

- Loop luar berjalan `n - 1` kali; tiap putaran satu elemen terbesar "mengapung" ke kanan.
- Loop dalam membandingkan `data[j]` dengan `data[j+1]` dan menukar jika kiri lebih besar. `n - 1 - i` menghindari memeriksa ulang bagian kanan yang sudah terurut.
- `input.clone()` menjaga array asli tidak berubah.

### Ukuran array langkah

Karena tidak boleh `ArrayList`, ukuran `Step[]` **dihitung dulu** lalu dialokasikan **sekali**, diisi dengan `steps[count++] = ...`.

- Bubble: jumlah langkah **pasti**, `n*(n-1)/2 + 2`.
- Selection dan Insertion: jumlah penukaran/geseran bergantung data, jadi alokasi **maksimum** `n*(n-1)/2 + (n-1) + 2`, lalu **dipotong** ke `count`:

```java
Step[] result = new Step[count];
System.arraycopy(steps, 0, result, 0, count);
return result;
```

Kalau rumus meleset (terlalu kecil), muncul `ArrayIndexOutOfBoundsException`. Algoritma baru harus **menghitung ulang** rumusnya.

### `SelectionSort.java`

Untuk tiap posisi `i`, cari nilai terkecil di sisa data (`min`) lewat perbandingan, lalu tukar sekali dengan `data[i]` jika perlu. Area terurut di kiri: `sortedTo = i - 1`.

### `InsertionSort.java`

Untuk tiap `i` mulai 1, ambil `key = data[i]`, geser elemen kiri yang lebih besar dari `key` ke kanan (`while`), lalu sisipkan `key`. Tiap geseran dan tiap penyisipan dicatat sebagai satu langkah. Area terurut di kiri membesar seiring `i`.

---

## 7. Algoritma Searching

Keduanya mengembalikan `SearchStep[]` dengan pola yang sama seperti Selection/Insertion: alokasi `n + 2` (maksimum), isi dengan `count++`, potong dengan `System.arraycopy`.

### `LinearSearch.java`

Cek posisi 0, 1, 2, ... satu per satu dengan `bandingkan(data[i], target) == 0`. Berhenti begitu ketemu (`found = true`). Jika sampai akhir tidak ketemu, catat langkah "tidak ditemukan".

### `BinarySearch.java`

**Data wajib sudah terurut.** Setiap langkah membuang setengah data:

```java
int mid = (low + high) / 2;
int hasil = Helper.bandingkan(data[mid], target);
if (hasil == 0)      -> ditemukan
else if (hasil < 0)  -> low = mid + 1   // target lebih besar, cari di kanan
else                 -> high = mid - 1  // target lebih kecil, cari di kiri
```

Perulangan `while (low <= high)` berhenti jika ditemukan atau rentang habis. Jumlah pengecekannya sekitar log2(n), jadi jauh lebih sedikit daripada Linear Search.

---

## 8. Panel GUI

### `SortingPanel.java`

- Komponen: dropdown algoritma, dropdown kecepatan, kolom data, tombol Mulai/Next Step/Auto Play, label penjelasan, label langkah, `JTextArea` teori di dalam `JScrollPane`, dan `BarPanel` untuk menggambar bar.
- Layout `BorderLayout`: atas = kontrol, tengah = `BarPanel`, bawah = label dan teori.
- **Kecepatan**: `JEDA_CEPAT = 400`, `JEDA_NORMAL = 800`, `JEDA_LAMBAT = 1500` ms. `jedaTerpilih()` mengubah pilihan dropdown menjadi jeda; mengganti pilihan langsung memanggil `timer.setDelay(...)`.
- **`Timer`** = jam internal Swing yang memanggil `next()` tiap jeda, sehingga animasi berjalan otomatis. `timer` dibuat **sebelum** `speedBox.setSelectedItem("Normal")`, karena memilih item memicu listener yang memakai `timer` (kalau belum ada: `NullPointerException`).
- **Event listener**: class ini `implements ActionListener`, dan semua komponen didaftarkan dengan `addActionListener(this)`. Semua kejadian (tombol, dropdown, dan `Timer`) masuk ke satu method `actionPerformed`, yang membedakan sumbernya dengan `e.getSource()`:

```java
public void actionPerformed(ActionEvent e) {
    Object sumber = e.getSource();
    if (sumber == startBtn) {
        start();
    } else if (sumber == nextBtn || sumber == timer) {
        next();
    } else if (sumber == autoBtn) {
        toggleAuto();
    } ...
}
```

Method utama:
- `start()`: validasi (`Helper.cekInput`), pilih `generate()` sesuai dropdown, set `current = 0`, tampilkan langkah 0, jalankan timer.
- `resetVisualisasi()`: hentikan timer, kosongkan `steps`, nonaktifkan Next (dipakai saat input tidak valid atau ganti algoritma).
- `next()`: maju satu langkah; di langkah terakhir timer berhenti dan Next dinonaktifkan.
- `toggleAuto()`: Play/Pause; jika data belum diproses panggil `start()` dulu; jika sudah di akhir, putar ulang dari awal.
- `tampilkanLangkah()`: isi label penjelasan dan penghitung, lalu `canvas.setStep(...)` yang menggambar ulang bar.

**Menggambar** dilakukan `BarPanel` (extends `JPanel`, file sendiri) yang meng-override `paintComponent`. Tinggi bar dihitung dari **urutan nilai** (1 = terkecil), yaitu berapa elemen lain yang lebih kecil, bukan dari nilai mentah, sehingga angka dan teks sama-sama bisa digambar. Warna: hijau = terurut, merah = dibandingkan dan ditukar, kuning = dibandingkan saja, biru = normal. Selain itu `BarPanel` menggambar:
- **legenda warna** di atas (kotak warna + keterangan),
- **nilai** di atas tiap bar dan **indeks** `[0]`, `[1]`, ... di bawahnya,
- **penanda posisi** di bawah bar yang sedang disorot: Bubble dan Insertion memakai `j` dan `j+1`; Selection memakai `min` dan `j` saat membandingkan, lalu `i` dan `min` saat menukar. Nama penanda ditentukan `namaPenanda()` berdasarkan algoritma yang diberikan lewat `setAlgoritma()`.

### `SearchingPanel.java`

Strukturnya mirip `SortingPanel` (dropdown Linear/Binary, kolom Data, kolom Cari, Mulai/Next/Auto, jeda tetap 1000 ms).

- `start()` memeriksa data (`cekInput`) dan target (satu nilai, tanpa koma atau spasi). Untuk Binary Search, data **diurutkan dulu** dengan `Helper.urutkan()` dan pengguna diberi tahu di teks info.
- `SearchCanvas` (file sendiri) menggambar kotak-kotak data dengan nomor indeks di atas dan penanda **L** (low), **M** (mid), **H** (high) di bawah. Kotak di luar rentang pencarian menjadi abu-abu, kotak `mid` kuning, dan hijau jika ditemukan. Di atas gambar ada legenda warna dan keterangan arti L, M, H.

### `StackQueuePanel.java`

Berbeda dari modul lain: tidak ada `generate()`. Pengguna menekan tombol dan struktur langsung berubah, jadi logikanya ada di panel. Kapasitas tetap `KAPASITAS = 8`.

- **Stack**: `isi[]` dan `top` (jumlah elemen). **Push**: `isi[top] = nilai; top++`. **Pop**: `top--` lalu ambil `isi[top]`. Yang terakhir masuk keluar duluan (**LIFO**).
- **Queue melingkar**: `isi[]`, `depan` (indeks elemen terdepan), dan `jumlah`. **Enqueue**: simpan di `isi[(depan + jumlah) % KAPASITAS]`, `jumlah++`. **Dequeue**: ambil `isi[depan]`, `depan = (depan + 1) % KAPASITAS`, `jumlah--`. Yang pertama masuk keluar duluan (**FIFO**). Operator `%` membuat indeks "berputar" ke 0 setelah mencapai ujung array, sehingga ruang yang sudah kosong dipakai lagi.
- Penuh dan kosong ditangani dengan pesan **overflow** (`top == KAPASITAS` atau `jumlah == KAPASITAS`) dan **underflow** (`top == 0` atau `jumlah == 0`).
- Dropdown mengganti nama tombol (Push/Pop atau Enqueue/Dequeue) dan mengosongkan data.
- Gambar dibuat oleh `StackQueueCanvas` (file sendiri). Panel mengirim isi terbaru lewat `gambarUlang()` yang memanggil `canvas.setData(isi, top, depan, jumlah, modeStack())`.
  - **Stack digambar vertikal**: `isi[0]` di dasar, elemen baru menumpuk ke atas, dan penanda `<- top` menunjuk puncak. Bentuk ini membuat sifat LIFO langsung terlihat.
  - **Queue digambar mendatar** dengan penanda `depan` dan `belakang`. Setelah Dequeue, kotak yang kosong ada di kiri dan `depan` bergeser, sehingga terlihat bahwa antrian berputar.

### `BarPanel.java` dan `BandingkanPanel.java`

- `BarPanel` menggambar bar dari **satu** `Step` (`setStep(s)`, `null` untuk mengosongkan). Dipakai oleh tab Sorting (satu buah) dan tab Bandingkan (dua berdampingan).
- `BandingkanPanel` punya dua dropdown (kiri dan kanan), satu kolom data, dan dua `BarPanel` dalam `GridLayout(1, 2)`.
- `start()` memanggil `generate()` dua kali pada **data yang sama** (lewat method `jalankan(pilihan, data)`).
- `next()` memajukan kedua sisi **serentak**; sisi yang lebih singkat berhenti di langkah akhirnya dan menunggu yang lain.
- Di bawah tiap sisi tampil statistik: langkah berjalan dari total, jumlah perbandingan, dan jumlah tukar/geser (dari `Helper`). Di akhir muncul kesimpulan algoritma mana yang lebih sedikit langkahnya.

---

## 9. Mode Kuis

Aturan: 5 soal per sesi, +10 poin per jawaban benar, skor di akhir, dan setiap jawaban (benar atau salah) menampilkan **penjelasan alasannya**.

### `Soal.java`
Menyimpan `pertanyaan`, `pilihan` (`String[]`), `jawaban` (salah satu isi `pilihan`), dan `penjelasan`.

### `Kuis.java`
Prinsip utamanya: **jawaban benar diambil dari hasil algoritma itu sendiri**, bukan ditulis manual, sehingga selalu cocok dengan animasi.

- `buatSoal(nomor)`: memilih modul lewat `nomor % 3` (0 = Sorting, 1 = Searching, 2 = Stack/Queue), sehingga 5 soal berurutan: Sorting, Searching, Stack/Queue, Sorting, Searching.
- `soalSorting()`: membuat 5 angka acak, menjalankan `BubbleSort.generate()`, memilih satu langkah acak, lalu bertanya "ditukar atau tidak?". Jawabannya dari `Step.swapped`, penjelasannya dari `Step.text`.
- `soalSearching()`: membuat 7 angka unik, mengurutkannya (`Helper.urutkan`), menjalankan `BinarySearch.generate()`, memilih satu pengecekan acak, lalu bertanya "ditemukan, cari di kiri, atau cari di kanan?". Jawaban "Ditemukan" dari `found`; kiri atau kanan ditentukan dari apakah `low` naik di langkah berikutnya (naik = buang bagian kiri = cari di kanan).
- `soalStackQueue()`: memasukkan 3 nilai ke array lalu mengeluarkan satu. Stack mengambil elemen terakhir (LIFO), Queue mengambil elemen pertama (FIFO). Bertanya "nilai mana yang keluar?".
- `acak(n)` menghasilkan bilangan acak `0..n-1`, dan `gabung(data)` menyatukan array menjadi teks dipisah koma (memakai penggabungan string dalam loop).

### `KuisPanel.java`
- Satu tombol bawah dipakai untuk beberapa fungsi: Mulai Kuis, Soal Berikutnya, Lihat Skor, dan Main Lagi (lewat method `lanjut()`).
- `tampilSoal()` membuat soal baru dan menampilkan pilihan sebagai tombol.
- `jawab(pilihan)` membandingkan dengan `pilihan.equals(soal.jawaban)`; jika benar, `skor += Kuis.POIN`. Lalu menampilkan "BENAR!" atau "SALAH. Jawaban yang benar: ..." beserta `soal.penjelasan`. Pengulangan jawaban dicegah oleh `if (sudahJawab) return;`. Setelah dijawab, tombol diwarnai: jawaban benar hijau, pilihan pemain yang salah merah, sisanya abu. Kotak penjelasan berlatar hijau muda (benar) atau merah muda (salah).
- `tampilSkorAkhir()` menampilkan skor dari total 50 dan pesan sesuai skor, dengan font besar (40 pt).
- `JProgressBar` di atas menunjukkan berapa soal dari 5 yang sudah dijawab.

---

## Ringkasan Alur Program

1. `Main.main()` membuka jendela dan menampilkan **menu**.
2. Klik **Mulai** → layar aplikasi dengan lima tab.
3. Di tab algoritma, `start()` memvalidasi input, memanggil `generate()`, lalu memutar animasi dengan `Timer`.
4. Tiap tick (atau klik **Next Step**) `current` bertambah, teks diperbarui, dan gambar digambar ulang.
5. Tab **Kuis** memanfaatkan `generate()` yang sama untuk membuat soal dan kunci jawabannya.

## Pemenuhan Konsep Kuliah

- **Variable, conditional, looping, method**: dipakai di seluruh file.
- **Array**: `String[]`, `Step[]`, `SearchStep[]`, serta Stack/Queue manual.
- **String function**: `split`, `trim`, `equals`, `indexOf`, `charAt`, `compareToIgnoreCase`, `Integer.parseInt`, dan penggabungan string untuk teks penjelasan.
- **Di luar materi kelas**: GUI Swing, animasi `Timer`, dan Mode Kuis.

## Istilah yang Mungkin Baru

- **Class**: cetakan objek. `Step` adalah class; `new Step(...)` membuat satu objeknya.
- **Method**: fungsi milik class, misal `generate()`, `start()`.
- **Constructor**: method khusus saat `new`, untuk mengisi nilai awal.
- **Array**: kumpulan data berukuran tetap, diakses lewat indeks mulai 0.
- **`implements ActionListener`**: class berjanji punya method `actionPerformed` untuk menangani klik. Komponen didaftarkan dengan `addActionListener(this)`; `this` = objek itu sendiri.
- **`e.getSource()`**: memberi tahu komponen mana yang memicu kejadian, dibandingkan dengan `==`.
- **`extends`**: class mewarisi isi class lain (misal `SortingPanel extends JPanel`).
- **`Timer`**: jam internal Swing yang memanggil method secara berkala.
- **`System.arraycopy`**: menyalin isi array ke array lain dengan cepat.
- **`clone()`**: membuat salinan array.
- **Overflow / Underflow**: mencoba menambah ke struktur yang penuh / mengambil dari struktur yang kosong.
- **LIFO / FIFO**: yang terakhir masuk keluar duluan (Stack) / yang pertama masuk keluar duluan (Queue).

> Catatan: kode sengaja tidak memakai lambda, inner class, ternary (`? :`), maupun `try/catch` agar sesuai materi dasar. Satu hal yang belum dikonfirmasi ke dosen: tipe generik pada dropdown (`JComboBox<String>`).
