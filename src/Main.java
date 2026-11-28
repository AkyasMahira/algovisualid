import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("AlgoVisual ID - Prototype");

            // CardLayout: dua layar bergantian, "menu" dan "app"
            CardLayout kartu = new CardLayout();
            JPanel wadah = new JPanel(kartu);

            JPanel appPanel = new JPanel(new BorderLayout());
            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Sorting", new SortingPanel());
            tabs.addTab("Searching", new SearchingPanel());
            tabs.addTab("Stack/Queue", new StackQueuePanel());
            // TODO: tab Kuis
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
            frame.setSize(900, 500);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}