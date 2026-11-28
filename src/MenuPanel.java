import javax.swing.*;
import java.awt.*;

// Layar menu pembuka: judul + tombol Mulai dan Keluar
public class MenuPanel extends JPanel {
    private JButton startBtn = new JButton("Mulai");
    private JButton exitBtn = new JButton("Keluar");

    // callback: dijalankan saat tombol Mulai diklik (diserahkan oleh Main)
    MenuPanel(Runnable onStart) {
        setLayout(new GridBagLayout());

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("AlgoVisual ID");
        judul.setFont(new Font("SansSerif", Font.BOLD, 48));
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Visualisasi Algoritma - Sorting, Searching, Stack/Queue");
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        startBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        isi.add(judul);
        isi.add(Box.createVerticalStrut(8));
        isi.add(sub);
        isi.add(Box.createVerticalStrut(24));
        isi.add(startBtn);
        isi.add(Box.createVerticalStrut(8));
        isi.add(exitBtn);
        add(isi);

        startBtn.addActionListener(e -> onStart.run());
        exitBtn.addActionListener(e -> System.exit(0));
    }
}