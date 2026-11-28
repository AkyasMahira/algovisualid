import javax.swing.*;
import java.awt.*;

// Panel penggambar bar untuk satu Step (dipakai tab Sorting dan Bandingkan)
// Susunan dari atas: legenda warna, nilai, bar, indeks, penanda (j, min, dst)
public class BarPanel extends JPanel {
    private Step step = null;
    private int algo = 0; // 0=Bubble, 1=Selection, 2=Insertion (menentukan nama penanda)

    // null = kosongkan gambar
    void setStep(Step s) {
        step = s;
        repaint();
    }

    void setAlgoritma(int algo) {
        this.algo = algo;
    }

    // Nama penanda untuk bar yang sedang disorot. posisi: 0 = bar a, 1 = bar b
    private String namaPenanda(Step s, int posisi) {
        if (algo == 1) {
            if (s.swapped) {
                if (posisi == 0) return "i";
                return "min";
            }
            if (posisi == 0) return "min";
            return "j";
        }
        // Bubble dan Insertion: a = j, b = j+1
        if (posisi == 0) return "j";
        return "j+1";
    }

    // Satu kotak warna + keterangan; mengembalikan posisi x berikutnya
    private int gambarLegenda(Graphics g, int x, int y, Color warna, String teks) {
        g.setColor(warna);
        g.fillRect(x, y, 16, 16);
        g.setColor(Tema.TEKS);
        g.drawString(teks, x + 22, y + 14);
        return x + 22 + g.getFontMetrics().stringWidth(teks) + 18;
    }

    // Menulis teks tepat di tengah kolom ke-i
    private void tulisTengah(Graphics g, String teks, int i, int w, int y) {
        int lebar = g.getFontMetrics().stringWidth(teks);
        g.drawString(teks, i * w + w / 2 - lebar / 2, y);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // legenda warna di atas
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        int x = 10;
        x = gambarLegenda(g, x, 8, Tema.BIRU, "Belum diproses");
        x = gambarLegenda(g, x, 8, Tema.KUNING, "Dibandingkan");
        x = gambarLegenda(g, x, 8, Tema.MERAH, "Ditukar/geser");
        x = gambarLegenda(g, x, 8, Tema.HIJAU, "Terurut");

        if (step == null) return;
        Step s = step;
        int n = s.data.length;
        int w = getWidth() / n;
        int atas = 60;    // ruang legenda + nilai di atas bar tertinggi
        int bawah = 55;   // ruang indeks dan penanda di bawah bar
        int dasar = getHeight() - bawah; // garis dasar bar
        for (int i = 0; i < n; i++) {
            // tinggi bar = urutan nilai (1 = terkecil), jadi angka dan huruf sama-sama bisa digambar
            int urutan = 1;
            for (int k = 0; k < n; k++) {
                if (Helper.bandingkan(s.data[k], s.data[i]) < 0) urutan++;
            }
            int h = urutan * (dasar - atas) / n;
            boolean terurut = (i >= s.sortedFrom || i <= s.sortedTo);
            if (terurut) {
                g.setColor(Tema.HIJAU);
            } else if (i == s.a || i == s.b) {
                if (s.swapped) g.setColor(Tema.MERAH);
                else g.setColor(Tema.KUNING);
            } else {
                g.setColor(Tema.BIRU);
            }
            g.fillRect(i * w + 3, dasar - h, w - 6, h);

            g.setColor(Tema.TEKS);
            g.setFont(new Font("SansSerif", Font.BOLD, 18));
            tulisTengah(g, s.data[i], i, w, dasar - h - 6);   // nilai di atas bar
            g.setFont(new Font("SansSerif", Font.PLAIN, 14));
            tulisTengah(g, "[" + i + "]", i, w, dasar + 18);  // indeks di bawah bar

            // penanda hanya untuk bar yang sedang disorot dan belum terurut
            if (!terurut && i == s.a) {
                g.setFont(new Font("SansSerif", Font.BOLD, 16));
                tulisTengah(g, namaPenanda(s, 0), i, w, dasar + 40);
            } else if (!terurut && i == s.b) {
                g.setFont(new Font("SansSerif", Font.BOLD, 16));
                tulisTengah(g, namaPenanda(s, 1), i, w, dasar + 40);
            }
        }
    }
}
