// Fungsi bantu: validasi input, perbandingan angka/teks, dan teks penjelasan
public class Helper {
    static final int MAKS_DATA = 15;
    static final int MAKS_PANJANG = 8;

    // Mengembalikan pesan error, atau null jika input valid
    static String cekInput(String input) {
        if (input == null || input.trim().equals("")) {
            return "Input kosong. Contoh: 5,3,8,1 atau b,a,d,c";
        }
        // hanya huruf, angka, minus, spasi, dan koma yang boleh
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (!(Character.isLetterOrDigit(c) || c == ',' || c == ' ' || c == '-')) {
                return "Pemisah harus koma (,). Karakter '" + c + "' tidak dikenali.";
            }
        }
        String[] parts = input.split(",", -1); // -1 agar koma di ujung ikut terhitung
        if (parts.length < 2) {
            return "Pemisah harus koma (,), bukan spasi. Contoh: 5,3,8,1";
        }
        if (parts.length > MAKS_DATA) {
            return "Maksimal " + MAKS_DATA + " data.";
        }
        for (int i = 0; i < parts.length; i++) {
            String item = parts[i].trim();
            if (item.equals("")) {
                return "Ada data kosong. Hindari koma ganda atau koma di ujung.";
            }
            if (item.indexOf(' ') >= 0) {
                return "Pemisah harus koma (,), bukan spasi. Contoh: 5,3,8,1";
            }
            if (item.length() > MAKS_PANJANG) {
                return "Tiap data maksimal " + MAKS_PANJANG + " karakter.";
            }
        }
        return null;
    }

    // "5, 3,b" -> {"5","3","b"} (panggil setelah cekInput bernilai null)
    static String[] parseInput(String input) {
        String[] parts = input.split(",", -1);
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        return parts;
    }

    // true jika s berisi bilangan bulat (boleh diawali minus), dicek huruf per huruf
    static boolean isAngka(String s) {
        int mulai = 0;
        if (s.length() > 0 && s.charAt(0) == '-') {
            mulai = 1;
        }
        if (s.length() == mulai) {
            return false; // kosong atau hanya "-"
        }
        for (int i = mulai; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    // <0 jika x sebelum y, 0 jika sama, >0 jika x setelah y
    // Aturan: angka dibandingkan sebagai angka, angka selalu sebelum teks,
    // teks dibandingkan berdasarkan abjad (huruf besar/kecil dianggap sama)
    static int bandingkan(String x, String y) {
        boolean xAngka = isAngka(x);
        boolean yAngka = isAngka(y);
        if (xAngka && yAngka) {
            return Integer.parseInt(x) - Integer.parseInt(y);
        }
        if (xAngka) return -1;
        if (yAngka) return 1;
        return x.compareToIgnoreCase(y);
    }

    // Mengurutkan array di tempat (Selection Sort sederhana) memakai bandingkan()
    static void urutkan(String[] data) {
        for (int i = 0; i < data.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < data.length; j++) {
                if (bandingkan(data[j], data[min]) < 0) min = j;
            }
            String temp = data[i];
            data[i] = data[min];
            data[min] = temp;
        }
    }

    // Jumlah perbandingan dari rekaman langkah. algo: 0=Bubble, 1=Selection, 2=Insertion.
    static int hitungPerbandingan(Step[] steps, int algo) {
        int jumlah = 0;
        if (algo == 2) {
            // Insertion hanya mencatat geseran dan penyisipan, jadi perbandingan dihitung ulang:
            // tiap geseran = 1 perbandingan, ditambah 1 perbandingan terakhir (yang gagal)
            // kecuali kunci sampai ke posisi 0 (tidak ada lagi elemen kiri untuk dibandingkan).
            int geser = 0;
            for (int i = 1; i < steps.length - 1; i++) { // lewati langkah awal dan selesai
                if (steps[i].swapped) {
                    geser++;
                    jumlah++;
                } else {
                    // langkah penyisipan; sortedTo = indeks kunci (i), geser == i berarti sampai posisi 0
                    if (geser < steps[i].sortedTo) jumlah++;
                    geser = 0;
                }
            }
            return jumlah;
        }
        for (int i = 0; i < steps.length; i++) {
            if (algo == 0 && steps[i].a >= 0) jumlah++;
            if (algo == 1 && steps[i].a >= 0 && !steps[i].swapped) jumlah++;
        }
        return jumlah;
    }

    // Jumlah penukaran (Bubble/Selection) atau geseran (Insertion)
    static int hitungPenukaran(Step[] steps) {
        int jumlah = 0;
        for (int i = 0; i < steps.length; i++) {
            if (steps[i].swapped) jumlah++;
        }
        return jumlah;
    }

    static String explainCompare(String x, String y) {
        if (bandingkan(x, y) > 0) {
            return "Bandingkan " + x + " dan " + y + ": " + x + " lebih besar, maka ditukar.";
        }
        return "Bandingkan " + x + " dan " + y + ": urutan sudah benar, tidak ditukar.";
    }

    // Selection Sort: bandingkan minimum sementara dengan kandidat
    static String explainSelection(String minVal, String curVal, boolean gantiMin) {
        if (gantiMin) {
            return "Bandingkan " + minVal + " dan " + curVal + ": " + curVal + " lebih kecil, jadi minimum baru.";
        }
        return "Bandingkan " + minVal + " dan " + curVal + ": " + minVal + " tetap minimum.";
    }

    // Selection Sort: menukar minimum ke posisi i
    static String explainSelectionSwap(String x, String y, int i, int min) {
        return "Tukar " + x + " (posisi " + i + ") dengan " + y + " (posisi " + min + ").";
    }

    // Insertion Sort: menggeser elemen yang lebih besar dari kunci ke kanan
    static String explainInsertionShift(String nilai, int dari, int ke) {
        return "Geser " + nilai + " dari posisi " + dari + " ke " + ke + " karena lebih besar dari kunci.";
    }

    // Insertion Sort: menaruh kunci di posisi yang benar
    static String explainInsertionPlace(String key, int posisi) {
        return "Sisipkan " + key + " di posisi " + posisi + ".";
    }

    // Teori singkat algoritma sesuai pilihan dropdown (0=Bubble, 1=Selection, 2=Insertion)
    static String penjelasanAlgoritma(int pilihan) {
        if (pilihan == 1) {
            return "Selection Sort\n\n"
                + "Cara kerja: cari nilai terkecil dari bagian yang belum terurut, lalu tukar dengan posisi paling kiri. "
                + "Setiap putaran, area terurut di kiri bertambah satu.\n\n"
                + "Kelebihan: jumlah penukaran sedikit, mudah dipahami.\n"
                + "Kekurangan: selalu membandingkan semua sisa data, jadi lambat untuk data besar.";
        }
        if (pilihan == 2) {
            return "Insertion Sort\n\n"
                + "Cara kerja: ambil satu 'kunci', geser elemen di kiri yang lebih besar ke kanan, "
                + "lalu sisipkan kunci di posisi yang tepat. Mirip menyusun kartu di tangan.\n\n"
                + "Kelebihan: cepat untuk data yang hampir terurut, sederhana.\n"
                + "Kekurangan: banyak pergeseran jika data benar-benar acak/terbalik.";
        }
        return "Bubble Sort\n\n"
            + "Cara kerja: bandingkan dua elemen bersebelahan, tukar jika urutannya salah. "
            + "Setiap putaran, nilai terbesar 'menggelembung' ke ujung kanan.\n\n"
            + "Kelebihan: paling sederhana dan mudah dijelaskan.\n"
            + "Kekurangan: paling lambat karena banyak perbandingan dan penukaran.";
    }
}
