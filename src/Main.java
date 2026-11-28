import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// Jendela utama. "implements ActionListener" = class ini sendiri yang menangani klik tombol Menu
public class Main extends JFrame implements ActionListener {
    static final int UKURAN_FONT = 18; // ukuran teks seluruh komponen

    // CardLayout: dua layar bergantian, "menu" dan "app"
    private CardLayout kartu = new CardLayout();
    private JPanel wadah = new JPanel(kartu);
    private JButton menuBtn = new JButton("Menu");

    Main() {
        super("AlgoVisual ID - Prototype");

        JPanel appPanel = new JPanel(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Sorting", new SortingPanel());
        tabs.addTab("Searching", new SearchingPanel());
        tabs.addTab("Stack/Queue", new StackQueuePanel());
        tabs.addTab("Bandingkan", new BandingkanPanel());
        tabs.addTab("Kuis", new KuisPanel());
        appPanel.add(tabs, BorderLayout.CENTER);

        // tombol kembali ke menu di atas aplikasi
        JPanel barAtas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        barAtas.add(menuBtn);
        appPanel.add(barAtas, BorderLayout.NORTH);
        Tema.tombol(menuBtn, Tema.ABU_TUA);
        menuBtn.addActionListener(this);

        // MenuPanel diberi kartu dan wadah supaya bisa pindah layar sendiri saat Mulai diklik
        wadah.add(new MenuPanel(kartu, wadah), "menu");
        wadah.add(appPanel, "app");
        kartu.show(wadah, "menu");

        add(wadah);
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Dipanggil saat tombol Menu diklik: kembali ke layar pembuka
    public void actionPerformed(ActionEvent e) {
        kartu.show(wadah, "menu");
    }

    // Mengganti font bawaan Swing untuk jenis komponen yang dipakai di aplikasi ini
    static void perbesarFont(int ukuran) {
        String[] nama = {"Button.font", "Label.font", "TextField.font", "TextArea.font",
                         "ComboBox.font", "List.font", "TabbedPane.font"};
        for (int i = 0; i < nama.length; i++) {
            UIManager.put(nama[i], new Font("SansSerif", Font.PLAIN, ukuran));
        }
    }

    public static void main(String[] args) {
        perbesarFont(UKURAN_FONT); // harus sebelum komponen dibuat
        Tema.pasang();
        new Main();
    }
}
