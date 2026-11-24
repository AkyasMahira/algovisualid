# Penjelasan Kode - AlgoVisual ID (Prototype)

Dokumen ini menjelaskan isi project ini dari dasar. Tujuannya supaya kamu bisa menjelaskan kodenya sendiri saat ditanya dosen.

## Gambaran Besar

Project ini adalah aplikasi **desktop** (bukan web) yang dibuat dengan Java dan library GUI bawaan Java bernama **Swing**. Aplikasi memvisualisasikan algoritma **Sorting** langkah-per-langkah: kamu masukkan deretan angka **atau teks**, lalu aplikasi menunjukkan bagaimana data itu diurutkan, satu perbandingan/penukaran pada satu waktu.

Ada 3 algoritma yang bisa dipilih lewat dropdown: **Bubble Sort**, **Selection Sort**, dan **Insertion Sort**.

Alur kerjanya:

1. Saat aplikasi dibuka, muncul **menu pembuka** (judul + tombol Mulai dan Keluar).
2. Klik **Mulai** → masuk ke layar utama (tab Sorting).
3. Pilih algoritma di dropdown, isi data (misal `5,3,8,1,9,2` atau `b,a,d,c`), pilih kecepatan.
4. Klik **Mulai** → program langsung menjalankan algoritma dari awal sampai selesai di belakang layar, tetapi setiap "langkah" (setiap perbandingan dan penukaran) disimpan sebagai objek `Step` ke dalam array. Lalu animasi langsung diputar otomatis.
5. **Next Step** untuk maju satu langkah manual, **Auto Play/Pause** untuk menjalankan/menghentikan animasi otomatis.
6. Di bawah ada **panel teori** yang menjelaskan cara kerja algoritma yang sedang dipilih, serta label penjelasan langkah saat ini.

File `.java` dan tanggung jawabnya:

| File | Peran |
|---|---|
| `Main.java` | Titik masuk aplikasi: jendela + perpindahan layar menu ↔ aplikasi |
| `MenuPanel.java` | Layar menu pembuka (judul, tombol Mulai/Keluar) |
| `SortingPanel.java` | Tampilan modul Sorting: input, kontrol, gambar bar, panel teori |
| `BubbleSort.java` | Logika algoritma Bubble Sort, mencatat setiap langkah |
| `SelectionSort.java` | Logika algoritma Selection Sort, mencatat setiap langkah |
| `InsertionSort.java` | Logika algoritma Insertion Sort, mencatat setiap langkah |
| `Step.java` | "Struct" sederhana yang menyimpan data satu langkah |
| `Helper.java` | Fungsi bantu: validasi input, perbandingan, dan penyusunan teks |

Ini mengikuti pola **"separation of concerns"**: logika algoritma (`BubbleSort`/`SelectionSort`/`InsertionSort`) dipisah dari tampilan (`SortingPanel`), supaya masing-masing mudah dibaca dan diubah tanpa saling mengganggu.

**Penting:** project ini **sengaja tidak memakai** `ArrayList`/collection framework lain. Semua kumpulan data memakai **array biasa** (`String[]`, `Step[]`).

---

## 1. `Main.java` - Titik Masuk Aplikasi

`Main` memakai **`CardLayout`** untuk berpindah antara dua "kartu"/layar: `"menu"` dan `"app"`.

```java
CardLayout kartu = new CardLayout();
JPanel wadah = new JPanel(kartu);

JPanel appPanel = new JPanel(new BorderLayout());
JTabbedPane tabs = new JTabbedPane();
tabs.addTab("Sorting", new SortingPanel());
// TODO: tab Searching, Stack/Queue, Kuis
appPanel.add(tabs, BorderLayout.CENTER);

JButton menuBtn = new JButton("Menu");
JPanel barAtas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
barAtas.add(menuBtn);
appPanel.add(barAtas, BorderLayout.NORTH);

MenuPanel menuPanel = new MenuPanel(() -> kartu.show(wadah, "app"));
menuBtn.addActionListener(e -> kartu.show(wadah, "menu"));

wadah.add(menuPanel, "menu");
wadah.add(appPanel, "app");
kartu.show(wadah, "menu");
```

- `JFrame` = jendela aplikasi.
- `CardLayout` = pengatur layout yang menumpuk beberapa panel seperti tumpukan kartu; hanya satu yang terlihat, bisa diganti dengan `show(wadah, "nama")`.
- `JTabbedPane` = komponen tab (seperti tab di browser). Saat ini baru 1 tab: "Sorting". Komentar `// TODO` menandai rencana tab lain.
- `MenuPanel menuPanel = new MenuPanel(callback)`: callback dijalankan saat tombol **Mulai** di menu diklik → pindah ke layar `"app"`.
- Tombol **Menu** di atas aplikasi untuk kembali ke layar pembuka.
- `SwingUtilities.invokeLater(...)` = pola standar Swing: semua kode GUI dijalankan di "Event Dispatch Thread" (thread khusus GUI). Aturan baku, cukup diikuti.
- `setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE)` = saat jendela ditutup, program berhenti.

---

## 2. `MenuPanel.java` - Layar Menu

```java
MenuPanel(Runnable onStart) {
    setLayout(new GridBagLayout());
    JPanel isi = new JPanel();
    isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
    ...
    isi.add(judul);
    isi.add(Box.createVerticalStrut(8)); // jarak vertikal 8px
    isi.add(sub);
    isi.add(Box.createVerticalStrut(24));
    isi.add(startBtn);
    isi.add(Box.createVerticalStrut(8));
    isi.add(exitBtn);
    add(isi);

    startBtn.addActionListener(e -> onStart.run());
    exitBtn.addActionListener(e -> System.exit(0));
}
```

- `GridBagLayout` dipakai di panel luar supaya isi menu berada **di tengah** layar.
- `BoxLayout.Y_AXIS` = menyusun komponen dari atas ke bawah.
- `Runnable onStart` = "fungsi yang diserahkan oleh `Main`". Saat tombol Mulai diklik, `onStart.run()` dipanggil → `Main` berpindah ke layar aplikasi. Ini contoh sederhana **callback**.
- `System.exit(0)` = `0` artinya keluar normal (tanpa error).

---

## 3. `Step.java` - Satu "Potret" Keadaan Array

```java
public class Step {
    String[] data;   // salinan array (angka atau teks) pada langkah ini
    int a, b;        // indeks yang sedang dibandingkan (-1 jika tidak ada)
    boolean swapped; // apakah ditukar
    int sortedFrom;  // indeks mulai bagian terurut di kanan (Bubble Sort)
    int sortedTo;    // indeks akhir bagian terurut di kiri (Selection/Insertion Sort)
    String text;     // penjelasan Bahasa Indonesia

    Step(String[] data, int a, int b, boolean swapped, int sortedFrom, int sortedTo, String text) {
        this.data = data.clone();
        this.a = a;
        this.b = b;
        this.swapped = swapped;
        this.sortedFrom = sortedFrom;
        this.sortedTo = sortedTo;
        this.text = text;
    }
}
```

`Step` adalah class sederhana berisi "data" saja, tanpa logika rumit. Anggap ini **foto/snapshot** array pada satu titik waktu.

- `data`: isi array pada saat itu. Tipe `String[]` (bukan `int[]`) supaya bisa menampung **angka maupun teks**.
- `a`, `b`: indeks dua elemen yang sedang dibandingkan (untuk mewarnai bar).
- `swapped`: apakah di langkah ini terjadi penukaran/geseran.
- `sortedFrom`: indeks mulai bagian yang sudah terurut **di kanan** (dipakai Bubble Sort, karena Bubble menaruh elemen terbesar di kanan).
- `sortedTo`: indeks akhir bagian yang sudah terurut **di kiri** (dipakai Selection/Insertion Sort, karena keduanya membangun area terurut dari kiri). Nilainya `-1` kalau bagian kiri belum ada yang terurut.
- `text`: kalimat penjelasan Bahasa Indonesia untuk langkah ini.

Constructor memanggil `data.clone()` — **penting**: membuat *salinan baru* array, bukan menyimpan referensi. Kalau tidak di-clone, semua objek `Step` akan menunjuk array yang sama, dan saat array diubah, semua `Step` lama ikut berubah. Dengan clone, setiap `Step` "membeku" sebagai potret di waktunya sendiri.

---

## 4. `Helper.java` - Fungsi Bantu

### Validasi dan parsing input

```java
static String cekInput(String input) { ... }   // mengembalikan pesan error, atau null jika valid
static String[] parseInput(String input) { ... } // "5, 3,b" -> {"5","3","b"}
```

- `cekInput` memeriksa: input kosong, karakter aneh (hanya huruf/angka/minus/spasi/koma boleh), pemisah **wajib koma**, minimal 2 dan maksimal `MAKS_DATA` (15) data, tidak boleh ada data kosong (koma ganda/koma di ujung), dan tiap data maksimal `MAKS_PANJANG` (8) karakter. Kalau ada masalah, mengembalikan **pesan error spesifik**; kalau valid, mengembalikan `null`.
- `parseInput` memecah teks dengan `split(",")` lalu `trim()` tiap potongan. Mengembalikan `String[]` (sesuai tipe baru).

### Perbandingan angka/teks

```java
static boolean isAngka(String s) { ... } // coba Integer.parseInt, true jika berhasil

static int bandingkan(String x, String y) {
    boolean xAngka = isAngka(x);
    boolean yAngka = isAngka(y);
    if (xAngka && yAngka) return Integer.parseInt(x) - Integer.parseInt(y);
    if (xAngka) return -1;
    if (yAngka) return 1;
    return x.compareToIgnoreCase(y);
}
```

Aturan `bandingkan` (mengembalikan `<0`, `0`, `>0`):
- Keduanya angka → dibandingkan **sebagai angka** (`"10"` > `"9"`).
- Angka selalu **sebelum** teks.
- Keduanya teks → dibandingkan berdasarkan **abjad**, tanpa peduli huruf besar/kecil (`compareToIgnoreCase`).

Semua algoritma sorting memakai `Helper.bandingkan()` supaya angka dan teks sama-sama didukung.

### Penyusun teks penjelasan

Method-method ini **hanya menyusun kalimat**, tidak melakukan logika sorting:

- `explainCompare(x, y)` — untuk Bubble Sort.
- `explainSelection(minVal, curVal, gantiMin)` — perbandingan minimum Selection Sort.
- `explainSelectionSwap(x, y, i, min)` — penukaran minimum ke posisi `i`.
- `explainInsertionShift(nilai, dari, ke)` — pergeseran elemen ke kanan (Insertion Sort).
- `explainInsertionPlace(key, posisi)` — menaruh kunci di posisi tepat.
- `penjelasanAlgoritma(pilihan)` — teks **teori** algoritma (cara kerja, kelebihan, kekurangan) sesuai dropdown: 0=Bubble, 1=Selection, 2=Insertion. Dipakai untuk panel teori di `SortingPanel`.

---

## 5. `BubbleSort.java` - Algoritma Inti (contoh pola)

Bubble Sort membandingkan dua elemen bersebelahan berulang kali, dan menukar kalau urutannya salah (kiri lebih besar dari kanan), sampai seluruh array terurut.

```java
static Step[] generate(String[] input) {
    String[] data = input.clone();
    int n = data.length;
    // jumlah langkah = 1 (awal) + n(n-1)/2 (perbandingan) + 1 (selesai)
    Step[] steps = new Step[n * (n - 1) / 2 + 2];
    int count = 0;
    steps[count++] = new Step(data, -1, -1, false, n, -1, "Data awal. Tekan Next Step untuk memulai.");

    for (int i = 0; i < n - 1; i++) {
        for (int j = 0; j < n - 1 - i; j++) {
            boolean swap = Helper.bandingkan(data[j], data[j + 1]) > 0;
            String text = Helper.explainCompare(data[j], data[j + 1]);
            if (swap) {
                String temp = data[j];
                data[j] = data[j + 1];
                data[j + 1] = temp;
            }
            steps[count++] = new Step(data, j, j + 1, swap, n - i, -1, text);
        }
    }
    steps[count++] = new Step(data, -1, -1, false, 0, -1, "Selesai! Semua data sudah terurut.");
    return steps;
}
```

### Logika Bubble Sort

- **Loop luar** (`for i`) berjalan `n - 1` kali. Tiap putaran, satu elemen terbesar yang belum terurut "mengapung" ke kanan.
- **Loop dalam** (`for j`) membandingkan `data[j]` dengan `data[j+1]`; kalau salah urut, ditukar pakai `temp`.
- `n - 1 - i` = optimisasi: elemen kanan yang sudah pasti terurut tidak diperiksa ulang.
- `sortedFrom = n - i` menandai bagian kanan yang sudah terurut (diwarnai hijau).

### Ukuran array langkah (pola yang HARUS diikuti)

Karena tidak boleh pakai `ArrayList`, ukuran `Step[]` **dihitung dulu** lalu dialokasikan **sekali**:

- Bubble Sort: jumlah langkah **pasti** = `n*(n-1)/2 + 2` (1 awal + semua perbandingan + 1 selesai). Jadi cukup alokasi sebesar itu.
- Variabel `count` melacak berapa langkah yang sudah terisi; `steps[count++] = ...` mengisi lalu menambah.

**Penting:** kalau menambah algoritma baru, **hitung ulang rumusnya**. Kalau alokasi kurang, akan muncul `ArrayIndexOutOfBoundsException`.

---

## 6. `SelectionSort.java` & `InsertionSort.java`

Keduanya memakai pola `generate(String[] input)` yang sama dengan Bubble Sort, tetapi **jumlah langkah bergantung data**. Karena itu ukuran array dibuat **maksimum**, lalu **dipotong** ke `count` sebelum dikembalikan:

```java
Step[] steps = new Step[n * (n - 1) / 2 + (n - 1) + 2]; // ukuran maksimum
...
Step[] result = new Step[count];
System.arraycopy(steps, 0, result, 0, count); // potong ke jumlah langkah sebenarnya
return result;
```

Hasilnya: panjang array `Step[]` yang dikembalikan = `count`, bukan rumus mentah.

### Selection Sort
- Untuk tiap posisi `i`, cari nilai terkecil di sisa data (`min`), lalu tukar dengan `data[i]`.
- Loop dalam hanya **membandingkan** (`Helper.bandingkan`), belum menukar; penukaran dilakukan sekali setelah minimum ditemukan.
- Area terurut ada **di kiri**, ditandai `sortedTo = i - 1`.

### Insertion Sort
- Untuk tiap `i` (mulai dari 1), ambil `key = data[i]`.
- Geser elemen-elemen kiri yang lebih besar dari `key` ke kanan (`while` + `data[j+1] = data[j]`), lalu sisipkan `key` di posisi yang benar.
- Tiap pergeseran dicatat sebagai satu langkah (geser), lalu penempatan `key` dicatat satu langkah lagi.
- Area terurut ada **di kiri**, ditandai `sortedTo = i - 1` (membesar seiring `i`).

---

## 7. `SortingPanel.java` - Tampilan (GUI)

File ini paling panjang: komponen GUI, event handling, gambar manual di canvas, dan panel teori.

### Komponen GUI

```java
private JComboBox<String> algoBox = new JComboBox<>(new String[]{"Bubble Sort", "Selection Sort", "Insertion Sort"});
private JComboBox<String> speedBox = new JComboBox<>(new String[]{"Cepat", "Normal", "Lambat"});
private JTextField inputField = new JTextField("5,3,8,1,9,2", 20);
private JLabel infoLabel = ...;
private JLabel counterLabel = new JLabel("Langkah: 0");
private JButton startBtn = new JButton("Mulai");
private JButton nextBtn = new JButton("Next Step");
private JButton autoBtn = new JButton("Auto Play");
private JTextArea teoriArea = new JTextArea(Helper.penjelasanAlgoritma(0));
private Canvas canvas = new Canvas();
```

- `JComboBox` = dropdown (pilih algoritma, pilih kecepatan).
- `JTextField` = kotak input teks.
- `JLabel` = teks statis (pesan & penjelasan langkah).
- `JButton` = tombol.
- `JTextArea` = area teks, dipakai untuk **panel teori**.
- `Canvas` = inner class custom untuk menggambar bar.

### Layout

```java
setLayout(new BorderLayout(5, 5));
// NORTH: algoBox, inputField, tombol, speedBox
// CENTER: canvas (bar)
// SOUTH: label langkah + JScrollPane(teoriArea)
```

- `NORTH` (atas): dropdown algoritma, input, tombol Mulai/Next/Auto, dropdown kecepatan.
- `CENTER`: `canvas`, tempat bar digambar (mengambil ruang terbesar).
- `SOUTH`: label penjelasan langkah + **panel teori** (`teoriArea` di dalam `JScrollPane` agar bisa digulir). Tingginya dibatasi (`setPreferredSize`) supaya bar tetap lega.

### Kecepatan

```java
private static final int JEDA_CEPAT = 400;
private static final int JEDA_NORMAL = 800;
private static final int JEDA_LAMBAT = 1500;

private int jedaTerpilih() {
    String pilihan = (String) speedBox.getSelectedItem();
    if ("Cepat".equals(pilihan)) return JEDA_CEPAT;
    if ("Lambat".equals(pilihan)) return JEDA_LAMBAT;
    return JEDA_NORMAL;
}
```

`jedaTerpilih()` mengubah pilihan dropdown (teks) menjadi jeda dalam milidetik. Dipakai saat membuat timer dan saat tombol Mulai/Auto diklik.

### Event Listener

```java
startBtn.addActionListener(e -> start());
nextBtn.addActionListener(e -> next());
autoBtn.addActionListener(e -> toggleAuto());

algoBox.addActionListener(e -> {
    resetVisualisasi();
    teoriArea.setText(Helper.penjelasanAlgoritma(algoBox.getSelectedIndex()));
    infoLabel.setText("Algoritma dipilih. Klik Mulai untuk menjalankan.");
});
speedBox.addActionListener(e -> timer.setDelay(jedaTerpilih()));

timer = new Timer(jedaTerpilih(), e -> next());
```

- `e -> start()` = **lambda**, fungsi kecil yang dijalankan saat tombol diklik.
- Ganti algoritma → visualisasi di-reset + panel teori diganti sesuai algoritma.
- Ganti kecepatan → `timer.setDelay(...)` langsung diterapkan.
- `Timer` = jam internal Swing yang memanggil `next()` tiap jeda → membuat animasi berjalan otomatis. **Catatan urutan:** `timer` dibuat **sebelum** `speedBox.setSelectedItem("Normal")`, karena memilih item memicu listener yang memakai `timer` (kalau timer belum ada → `NullPointerException`).

### Method utama

**`start()`** — saat tombol Mulai diklik:
```java
String error = Helper.cekInput(inputField.getText());
if (error != null) { resetVisualisasi(); infoLabel.setText(error); return; }
String[] data = Helper.parseInput(inputField.getText());
timer.stop();
int pilihan = algoBox.getSelectedIndex();
if (pilihan == 1) steps = SelectionSort.generate(data);
else if (pilihan == 2) steps = InsertionSort.generate(data);
else steps = BubbleSort.generate(data);
current = 0;
nextBtn.setEnabled(true);
autoBtn.setEnabled(true);
tampilkanLangkah();
timer.setDelay(jedaTerpilih());
timer.start();
autoBtn.setText("Pause");
```
Validasi input, hasilkan semua langkah sesuai algoritma terpilih, lalu **langsung memutar animasi otomatis** dari langkah 0 memakai kecepatan terpilih.

**`resetVisualisasi()`** — mengosongkan tampilan (dipakai saat input tidak valid / ganti algoritma). Menghentikan timer, mengosongkan `steps`, reset `current`, menonaktifkan Next, tetapi Auto tetap aktif.

**`next()`** — maju satu langkah; kalau sudah di langkah terakhir, hentikan timer, ubah tombol Auto jadi "Auto Play", nonaktifkan Next. **Auto tetap aktif** supaya bisa diputar ulang.

**`toggleAuto()`** — Play/Pause:
```java
if (steps.length == 0) { start(); if (steps.length == 0) return; } // belum ada data -> mulai dulu
if (timer.isRunning()) { timer.stop(); autoBtn.setText("Auto Play"); }
else {
    if (current >= steps.length - 1) { current = 0; tampilkanLangkah(); } // replay dari awal
    timer.setDelay(jedaTerpilih());
    timer.start();
    autoBtn.setText("Pause");
}
```
Kalau timer jalan → berhenti. Kalau tidak → jalankan (atau putar ulang dari awal kalau sudah di akhir). Kalau data belum diproses, panggil `start()` dulu.

**`tampilkanLangkah()`** — update tampilan sesuai `current`:
```java
infoLabel.setText(steps[current].text);
counterLabel.setText("Langkah: " + current + " / " + (steps.length - 1));
canvas.repaint();
```
`canvas.repaint()` memicu `paintComponent` untuk menggambar ulang bar.

### `Canvas` - Inner Class untuk Menggambar

```java
private class Canvas extends JPanel {
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (steps.length == 0) return;
        Step s = steps[current];
        int n = s.data.length;
        int w = getWidth() / n;
        for (int i = 0; i < n; i++) {
            // tinggi bar = urutan nilai (1 = terkecil) -> angka & huruf sama-sama bisa digambar
            int urutan = 1;
            for (int k = 0; k < n; k++) {
                if (Helper.bandingkan(s.data[k], s.data[i]) < 0) urutan++;
            }
            int h = urutan * (getHeight() - 40) / n;
            if (i >= s.sortedFrom || i <= s.sortedTo) g.setColor(new Color(120, 200, 120)); // terurut
            else if (i == s.a || i == s.b) g.setColor(s.swapped ? new Color(230, 90, 90) : new Color(240, 200, 60));
            else g.setColor(new Color(100, 150, 220));
            g.fillRect(i * w + 4, getHeight() - h - 20, w - 8, h);
            g.setColor(Color.BLACK);
            g.drawString(s.data[i], i * w + w / 2 - 5, getHeight() - 5);
        }
    }
}
```

`Canvas` adalah **inner class** (class di dalam class) yang meng-extend `JPanel` dan meng-override `paintComponent` — cara standar menggambar custom di Swing.

Untuk setiap elemen `i`:
1. **Tinggi bar** dihitung dari **urutan nilai** (1 = terkecil), bukan dari nilai mentah. Caranya: hitung berapa elemen lain yang lebih kecil dari `data[i]` (pakai `Helper.bandingkan`). Dengan urutan, angka **dan teks** sama-sama bisa digambar dengan tinggi berbeda.
2. **Warna bar**:
   - Hijau (`120, 200, 120`) jika sudah terurut (`i >= s.sortedFrom` untuk Bubble, atau `i <= s.sortedTo` untuk Selection/Insertion).
   - Merah (`230, 90, 90`) jika sedang dibandingkan **dan** ditukar.
   - Kuning (`240, 200, 60`) jika sedang dibandingkan tapi tidak ditukar.
   - Biru (`100, 150, 220`) untuk kondisi normal lainnya.
3. `g.fillRect(...)` menggambar bar; `g.drawString(...)` menulis nilainya di bawah bar.

---

## Ringkasan Alur Program Secara Utuh

1. `Main.main()` membuka jendela dengan `CardLayout`, menampilkan **menu** dulu.
2. Klik **Mulai** di menu → pindah ke layar aplikasi (tab Sorting).
3. Pilih algoritma (panel teori ikut berganti), isi data, pilih kecepatan, klik **Mulai**.
4. `SortingPanel.start()` memvalidasi input (`Helper.cekInput`), memanggil `generate()` algoritma terpilih, lalu memutar animasi otomatis.
5. `generate()` menjalankan algoritma penuh dan membungkus tiap langkah jadi `Step` dalam array `Step[]` (ukuran dihitung manual, tanpa `ArrayList`).
6. Tiap tick `Timer` (atau klik **Next Step**), `current` bertambah, `tampilkanLangkah()` update teks + `Canvas` menggambar ulang bar.
7. Warna bar (hijau/merah/kuning/biru) menunjukkan area terurut, mana yang dibandingkan, dan apakah ditukar/digeser.

## Istilah yang Mungkin Baru

- **Class**: cetakan untuk membuat objek. Contoh: `Step` adalah class; `new Step(...)` membuat satu objeknya.
- **Method**: fungsi milik class, misal `generate()`, `start()`.
- **Constructor**: method khusus saat `new` sebuah objek, untuk mengisi nilai awal.
- **Array (`String[]`, `Step[]`)**: kumpulan data ukuran tetap, diakses lewat indeks mulai 0.
- **Lambda (`e -> start()`)**: cara singkat menulis fungsi kecil tanpa class terpisah.
- **Callback (`Runnable`)**: fungsi yang "dititipkan" ke komponen untuk dipanggil belakangan (mis. tombol Mulai di menu memanggil kode milik `Main`).
- **`Timer`**: jam internal Swing yang memanggil method secara berkala.
- **Inner class (`Canvas`)**: class di dalam class lain, karena hanya dipakai di situ.
- **`System.arraycopy`**: menyalin sebagian/seluruh isi array ke array lain dengan cepat.
- **`compareToIgnoreCase`**: membandingkan dua teks berdasarkan abjad tanpa membedakan huruf besar/kecil.