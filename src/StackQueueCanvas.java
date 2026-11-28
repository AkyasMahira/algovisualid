import javax.swing.*;
import java.awt.*;

// Menggambar Stack (menumpuk ke atas) atau Queue (berjajar mendatar).
// Datanya dikirim panel lewat setData().
public class StackQueueCanvas extends JPanel {
    private String[] isi = null;
    private int top = 0;
    private int depan = 0;
    private int jumlah = 0;
    private boolean stack = true;

    void setData(String[] isi, int top, int depan, int jumlah, boolean stack) {
        this.isi = isi;
        this.top = top;
        this.depan = depan;
        this.jumlah = jumlah;
        this.stack = stack;
        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (isi == null) return;
        if (stack) {
            gambarStack(g);
        } else {
            gambarQueue(g);
        }
    }

    // Stack: isi[0] di dasar, isi[top-1] di puncak. Masuk dan keluar lewat atas (LIFO).
    private void gambarStack(Graphics g) {
        int kapasitas = isi.length;
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        g.setColor(Tema.TEKS);
        g.drawString("STACK (LIFO): masuk dan keluar lewat atas", 20, 30);

        int tinggiKotak = (getHeight() - 90) / kapasitas;
        if (tinggiKotak > 50) tinggiKotak = 50;
        int lebarKotak = 200;
        int x = getWidth() / 2 - lebarKotak / 2;
        int dasar = getHeight() - 30; // garis bawah tumpukan

        for (int i = 0; i < kapasitas; i++) {
            int y = dasar - (i + 1) * tinggiKotak; // i = 0 paling bawah
            if (isi[i] != null) g.setColor(Tema.BIRU);
            else g.setColor(Tema.ABU);
            g.fillRect(x, y + 2, lebarKotak, tinggiKotak - 4);

            g.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g.setColor(Tema.TEKS);
            g.drawString("[" + i + "]", x - 40, y + tinggiKotak / 2 + 5);
            if (isi[i] != null) {
                g.setFont(new Font("SansSerif", Font.BOLD, 20));
                g.setColor(Color.WHITE);
                int lebar = g.getFontMetrics().stringWidth(isi[i]);
                g.drawString(isi[i], x + lebarKotak / 2 - lebar / 2, y + tinggiKotak / 2 + 7);
            }
            if (top > 0 && i == top - 1) {
                g.setFont(new Font("SansSerif", Font.BOLD, 20));
                g.setColor(Tema.MERAH);
                g.drawString("<- top", x + lebarKotak + 15, y + tinggiKotak / 2 + 7);
            }
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g.setColor(Tema.TEKS);
        g.drawString("Terisi: " + top + " / " + kapasitas, 20, getHeight() - 10);
    }

    // Queue (melingkar): berjajar mendatar, masuk di belakang, keluar dari depan (FIFO)
    private void gambarQueue(Graphics g) {
        int kapasitas = isi.length;
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        g.setColor(Tema.TEKS);
        g.drawString("QUEUE (FIFO): masuk di belakang, keluar dari depan", 20, 30);

        int w = getWidth() / kapasitas;
        int y = getHeight() / 2 - 25;
        for (int i = 0; i < kapasitas; i++) {
            if (isi[i] != null) g.setColor(Tema.BIRU);
            else g.setColor(Tema.ABU);
            g.fillRect(i * w + 4, y, w - 8, 50);

            g.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g.setColor(Tema.TEKS);
            tulisTengah(g, "[" + i + "]", i, w, y - 8);
            if (isi[i] != null) {
                g.setFont(new Font("SansSerif", Font.BOLD, 20));
                g.setColor(Color.WHITE);
                tulisTengah(g, isi[i], i, w, y + 32);
            }

            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            g.setColor(Tema.MERAH);
            if (jumlah > 0 && i == depan) tulisTengah(g, "depan", i, w, y + 75);
            if (jumlah > 0 && i == (depan + jumlah - 1) % kapasitas) tulisTengah(g, "belakang", i, w, y + 95);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g.setColor(Tema.TEKS);
        g.drawString("Terisi: " + jumlah + " / " + kapasitas, 20, getHeight() - 10);
    }

    private void tulisTengah(Graphics g, String teks, int i, int w, int y) {
        int lebar = g.getFontMetrics().stringWidth(teks);
        g.drawString(teks, i * w + w / 2 - lebar / 2, y);
    }
}
