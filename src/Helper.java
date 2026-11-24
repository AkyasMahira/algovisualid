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

    static boolean isAngka(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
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
}
