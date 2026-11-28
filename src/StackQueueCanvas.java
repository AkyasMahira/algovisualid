import javax.swing.*;
import java.awt.*;

// Menggambar kotak-kotak Stack/Queue. Datanya dikirim panel lewat setData().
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
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        if (isi == null) return;
        int kapasitas = isi.length;
        int w = getWidth() / kapasitas;
        int y = getHeight() / 2 - 25;
        for (int i = 0; i < kapasitas; i++) {
            if (isi[i] != null) g.setColor(new Color(100, 150, 220));
            else g.setColor(new Color(225, 225, 225));
            g.fillRect(i * w + 4, y, w - 8, 50);
            g.setColor(Color.BLACK);
            g.drawRect(i * w + 4, y, w - 8, 50);
            if (isi[i] != null) g.drawString(isi[i], i * w + w / 2 - 6, y + 30);
            g.drawString("" + i, i * w + w / 2 - 3, y - 6);

            String tanda = "";
            if (stack) {
                if (top > 0 && i == top - 1) tanda = "top";
            } else if (jumlah > 0) {
                if (i == depan) tanda = "depan";
                if (i == (depan + jumlah - 1) % kapasitas) tanda = tanda + " belakang";
            }
            g.drawString(tanda, i * w + 6, y + 70);
        }
        int terisi = jumlah;
        if (stack) terisi = top;
        g.drawString("Terisi: " + terisi + " / " + kapasitas, 10, getHeight() - 10);
    }
}
