import javax.swing.*;
import java.awt.*;

// Menggambar kotak-kotak data Searching, dengan penanda L (low), M (mid), H (high)
public class SearchCanvas extends JPanel {
    private SearchStep step = null;

    // null = kosongkan gambar
    void setStep(SearchStep s) {
        step = s;
        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        if (step == null) return;
        SearchStep s = step;
        int n = s.data.length;
        int w = getWidth() / n;
        int y = getHeight() / 2 - 25;
        for (int i = 0; i < n; i++) {
            boolean dalamRentang = (s.low < 0) || (i >= s.low && i <= s.high);
            if (i == s.mid && s.found) g.setColor(Tema.HIJAU);
            else if (i == s.mid) g.setColor(Tema.KUNING);
            else if (dalamRentang) g.setColor(Tema.BIRU);
            else g.setColor(Tema.ABU); // sudah dibuang dari pencarian
            g.fillRect(i * w + 4, y, w - 8, 50);
            g.setColor(Tema.TEKS);
            g.drawString(s.data[i], i * w + w / 2 - 6, y + 30);
            g.drawString("" + i, i * w + w / 2 - 3, y - 6);

            // penanda di bawah kotak
            String tanda = "";
            if (i == s.low) tanda = tanda + "L";
            if (i == s.mid) tanda = tanda + "M";
            if (i == s.high) tanda = tanda + "H";
            g.drawString(tanda, i * w + w / 2 - 5, y + 70);
        }
    }
}
