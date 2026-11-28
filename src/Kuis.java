// Pembuat soal kuis. Jawaban benar selalu diambil dari hasil algoritma (Step / SearchStep),
// bukan ditulis manual, supaya cocok dengan animasi.
public class Kuis {
    static final int JUMLAH_SOAL = 5;
    static final int POIN = 10;

    // nomor soal 0..4 -> modul bergantian: Sorting, Searching, Stack/Queue, Sorting, Searching
    static Soal buatSoal(int nomor) {
        int modul = nomor % 3;
        if (modul == 0) return soalSorting();
        if (modul == 1) return soalSearching();
        return soalStackQueue();
    }

    // bilangan acak 0..n-1
    static int acak(int n) {
        return (int) (Math.random() * n);
    }

    static String gabung(String[] data) {
        String hasil = "";
        for (int i = 0; i < data.length; i++) {
            if (i > 0) hasil = hasil + ", ";
            hasil = hasil + data[i];
        }
        return hasil;
    }

    // Tebak hasil perbandingan Bubble Sort: ditukar atau tidak
    static Soal soalSorting() {
        String[] data = new String[5];
        for (int i = 0; i < data.length; i++) {
            data[i] = "" + (1 + acak(30));
        }
        Step[] steps = BubbleSort.generate(data);
        // langkah 0 = awal dan langkah terakhir = selesai, jadi pilih di antaranya
        int k = 1 + acak(steps.length - 2);
        Step sebelum = steps[k - 1];
        Step s = steps[k];
        String x = sebelum.data[s.a];
        String y = sebelum.data[s.b];

        String pertanyaan = "Bubble Sort sedang berjalan.\n"
            + "Data sekarang: " + gabung(sebelum.data) + "\n"
            + "Langkah berikutnya membandingkan " + x + " (posisi " + s.a + ") dan "
            + y + " (posisi " + s.b + ").\nApa yang terjadi?";
        String jawaban = "Tidak ditukar";
        if (s.swapped) jawaban = "Ditukar";
        return new Soal(pertanyaan, new String[]{"Ditukar", "Tidak ditukar"}, jawaban, s.text);
    }

    // Tebak arah Binary Search: ditemukan, cari di kiri, atau cari di kanan
    static Soal soalSearching() {
        int n = 7;
        String[] data = new String[n];
        for (int i = 0; i < n; i++) {
            // isi angka unik: ulangi sampai belum ada di data
            String angka = "";
            boolean sudahAda = true;
            while (sudahAda) {
                angka = "" + (1 + acak(40));
                sudahAda = false;
                for (int j = 0; j < i; j++) {
                    if (data[j].equals(angka)) sudahAda = true;
                }
            }
            data[i] = angka;
        }
        Helper.urutkan(data);
        // target: separuh kemungkinan ada di data, separuh acak
        String target = "" + (1 + acak(40));
        if (acak(2) == 0) target = data[acak(n)];
        SearchStep[] steps = BinarySearch.generate(data, target);

        // hitung langkah pengecekan (yang punya mid) lalu pilih satu secara acak
        int jumlahCek = 0;
        while (jumlahCek + 1 < steps.length && steps[jumlahCek + 1].mid >= 0) {
            jumlahCek++;
        }
        int k = 1 + acak(jumlahCek);
        SearchStep s = steps[k];

        String jawaban;
        if (s.found) {
            jawaban = "Ditemukan";
        } else if (steps[k + 1].low > s.low) {
            jawaban = "Cari di kanan"; // batas bawah naik = buang bagian kiri
        } else {
            jawaban = "Cari di kiri";
        }
        String pertanyaan = "Binary Search mencari " + target + " pada data terurut:\n"
            + gabung(data) + "\n"
            + "Rentang saat ini: posisi " + s.low + " sampai " + s.high + ".\n"
            + "Posisi tengah = " + s.mid + " (nilainya " + s.data[s.mid] + ").\nLangkah berikutnya?";
        return new Soal(pertanyaan, new String[]{"Ditemukan", "Cari di kiri", "Cari di kanan"}, jawaban, s.text);
    }

    // Tebak elemen yang keluar dari Stack (LIFO) atau Queue (FIFO), disimulasikan dengan array manual
    static Soal soalStackQueue() {
        String[] nilai = new String[3];
        for (int i = 0; i < 3; i++) {
            String angka = "";
            boolean sudahAda = true;
            while (sudahAda) {
                angka = "" + (1 + acak(20));
                sudahAda = false;
                for (int j = 0; j < i; j++) {
                    if (nilai[j].equals(angka)) sudahAda = true;
                }
            }
            nilai[i] = angka;
        }
        boolean stack = acak(2) == 0;

        // simulasi: masukkan 3 nilai ke array lalu keluarkan satu
        String[] isi = new String[3];
        int jumlah = 0;
        for (int i = 0; i < 3; i++) {
            isi[jumlah] = nilai[i];
            jumlah++;
        }
        String keluar;
        String penjelasan;
        if (stack) {
            keluar = isi[jumlah - 1]; // Pop mengambil dari top
            penjelasan = "Stack bersifat LIFO (Last In First Out): yang terakhir masuk, yaitu "
                + keluar + ", keluar lebih dulu.";
        } else {
            keluar = isi[0]; // Dequeue mengambil dari depan
            penjelasan = "Queue bersifat FIFO (First In First Out): yang pertama masuk, yaitu "
                + keluar + ", keluar lebih dulu.";
        }
        String nama = "Queue";
        String aksi = "Dequeue";
        if (stack) {
            nama = "Stack";
            aksi = "Pop";
        }
        String pertanyaan = "Nilai dimasukkan berurutan ke dalam " + nama + ": " + gabung(nilai) + ".\n"
            + "Lalu dilakukan " + aksi + " satu kali.\nNilai mana yang keluar?";
        return new Soal(pertanyaan, nilai, keluar, penjelasan);
    }
}
