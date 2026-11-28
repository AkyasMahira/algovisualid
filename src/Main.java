import javax.swing.*;
import java.awt.*;

public class Main {
    static final int UKURAN_FONT = 18; // ukuran teks seluruh komponen

    // Mengganti semua font bawaan Swing (tombol, label, kolom input, dll) ke ukuran baru
    static void perbesarFont(int ukuran) {
        Object[] kunci = UIManager.getDefaults().keySet().toArray();
        for (int i = 0; i < kunci.length; i++) {
            Object nilai = UIManager.get(kunci[i]);
            if (nilai instanceof Font) {
                Font lama = (Font) nilai;
                UIManager.put(kunci[i], lama.deriveFont((float) ukuran));
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            perbesarFont(UKURAN_FONT);
            JFrame frame = new JFrame("AlgoVisual ID - Prototype");

            // CardLayout: dua layar bergantian, "menu" dan "app"
            CardLayout kartu = new CardLayout();
            JPanel wadah = new JPanel(kartu);

            JPanel appPanel = new JPanel(new BorderLayout());
            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Sorting", new SortingPanel());
            tabs.addTab("Searching", new SearchingPanel());
            tabs.addTab("Stack/Queue", new StackQueuePanel());
            tabs.addTab("Bandingkan", new BandingkanPanel());
            tabs.addTab("Kuis", new KuisPanel());
            appPanel.add(tabs, BorderLayout.CENTER);

            // tombol kembali ke menu di atas aplikasi
            JButton menuBtn = new JButton("Menu");
            JPanel barAtas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            barAtas.add(menuBtn);
            appPanel.add(barAtas, BorderLayout.NORTH);

            // Mulai -> tampilkan aplikasi; Menu -> kembali ke pembuka
            MenuPanel menuPanel = new MenuPanel(() -> kartu.show(wadah, "app"));
            menuBtn.addActionListener(e -> kartu.show(wadah, "menu"));

            wadah.add(menuPanel, "menu");
            wadah.add(appPanel, "app");
            kartu.show(wadah, "menu");

            frame.add(wadah);
            frame.setSize(1200, 700);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}