import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// Layar menu pembuka: judul + tombol Mulai dan Keluar
public class MenuPanel extends JPanel implements ActionListener {
    private JButton startBtn = new JButton("Mulai");
    private JButton exitBtn = new JButton("Keluar");
    private CardLayout kartu;
    private JPanel wadah;

    // kartu dan wadah milik Main, dipakai untuk pindah ke layar "app"
    MenuPanel(CardLayout kartu, JPanel wadah) {
        this.kartu = kartu;
        this.wadah = wadah;
        setLayout(new GridBagLayout());

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("AlgoVisual ID");
        judul.setFont(new Font("SansSerif", Font.BOLD, 48));
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Sorting, Searching, Stack/Queue, Bandingkan, Kuis");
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

        startBtn.addActionListener(this);
        exitBtn.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == startBtn) {
            kartu.show(wadah, "app");
        } else {
            System.exit(0); // 0 = keluar normal
        }
    }
}
