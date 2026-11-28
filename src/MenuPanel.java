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
        setBackground(new Color(227, 242, 253)); // biru sangat muda, beda dari layar aplikasi

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false); // transparan, supaya latar biru muda terlihat

        JLabel judul = new JLabel("AlgoVisual ID");
        judul.setFont(new Font("SansSerif", Font.BOLD, 56));
        judul.setForeground(Tema.BIRU);
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Belajar algoritma lewat visual, langkah demi langkah");
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 22));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Sorting  |  Searching  |  Stack/Queue  |  Bandingkan  |  Kuis");
        sub.setForeground(Tema.ABU_TUA);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sdg = new JLabel("SDG 4: Quality Education");
        sdg.setForeground(Tema.ORANYE);
        sdg.setAlignmentX(Component.CENTER_ALIGNMENT);

        Tema.tombol(startBtn, Tema.HIJAU);
        Tema.tombol(exitBtn, Tema.ABU_TUA);
        startBtn.setFont(new Font("SansSerif", Font.BOLD, 26));
        startBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        isi.add(judul);
        isi.add(Box.createVerticalStrut(8));
        isi.add(tagline);
        isi.add(Box.createVerticalStrut(8));
        isi.add(sub);
        isi.add(Box.createVerticalStrut(8));
        isi.add(sdg);
        isi.add(Box.createVerticalStrut(36));
        isi.add(startBtn);
        isi.add(Box.createVerticalStrut(12));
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
