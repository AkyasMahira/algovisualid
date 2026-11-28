import javax.swing.*;
import java.awt.*;

// Panel penggambar bar untuk satu Step (dipakai tab Sorting dan Bandingkan)
public class BarPanel extends JPanel {
    private Step step = null;

    // null = kosongkan gambar
    void setStep(Step s) {
        step = s;
        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        if (step == null) return;
        Step s = step;
        int n = s.data.length;
        int w = getWidth() / n;
        for (int i = 0; i < n; i++) {
            // tinggi bar = urutan nilai (1 = terkecil), jadi angka dan huruf sama-sama bisa digambar
            int urutan = 1;
            for (int k = 0; k < n; k++) {
                if (Helper.bandingkan(s.data[k], s.data[i]) < 0) urutan++;
            }
            int h = urutan * (getHeight() - 40) / n;
            if (i >= s.sortedFrom || i <= s.sortedTo) {
                g.setColor(new Color(120, 200, 120)); // terurut (kanan untuk Bubble, kiri untuk Selection/Insertion)
            } else if (i == s.a || i == s.b) {
                if (s.swapped) g.setColor(new Color(230, 90, 90));
                else g.setColor(new Color(240, 200, 60));
            } else {
                g.setColor(new Color(100, 150, 220));
            }
            g.fillRect(i * w + 3, getHeight() - h - 20, w - 6, h);
            g.setColor(Color.BLACK);
            g.drawString(s.data[i], i * w + w / 2 - 6, getHeight() - 5);
        }
    }
}
