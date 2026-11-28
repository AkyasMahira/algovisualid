import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// Mode Bandingkan: dua algoritma sorting berdampingan pada data yang sama
public class BandingkanPanel extends JPanel implements ActionListener {
    private static final String[] NAMA = {"Bubble Sort", "Selection Sort", "Insertion Sort"};
    private JComboBox<String> kiriBox = new JComboBox<>(NAMA);
    private JComboBox<String> kananBox = new JComboBox<>(NAMA);
    private JTextField inputField = new JTextField("5,3,8,1,9,2", 16);
    private JButton startBtn = new JButton("Mulai");
    private JButton nextBtn = new JButton("Next Step");
    private JButton autoBtn = new JButton("Auto Play");
    private JLabel infoLabel = new JLabel("Pilih dua algoritma, isi data, lalu klik Mulai.");
    private BarPanel kiriBar = new BarPanel();
    private BarPanel kananBar = new BarPanel();
    private JLabel kiriStat = new JLabel(" ");
    private JLabel kananStat = new JLabel(" ");

    private static final int JEDA = 800;
    private Step[] kiriSteps = new Step[0];
    private Step[] kananSteps = new Step[0];
    private int kiriNo = 0;
    private int kananNo = 0;
    private Timer timer;

    public BandingkanPanel() {
        setLayout(new BorderLayout(5, 5));
        kananBox.setSelectedIndex(1); // default: Bubble vs Selection

        JPanel top = new JPanel();
        top.add(new JLabel("Kiri:"));
        top.add(kiriBox);
        top.add(new JLabel("Kanan:"));
        top.add(kananBox);
        top.add(new JLabel("Data:"));
        top.add(inputField);
        top.add(startBtn);
        top.add(nextBtn);
        top.add(autoBtn);
        add(top, BorderLayout.NORTH);

        // dua kolom: kiri dan kanan, masing-masing judul + bar + statistik
        JPanel tengah = new JPanel(new GridLayout(1, 2, 10, 0));
        tengah.add(buatKolom(kiriBar, kiriStat));
        tengah.add(buatKolom(kananBar, kananStat));
        add(tengah, BorderLayout.CENTER);
        add(infoLabel, BorderLayout.SOUTH);

        Tema.tombol(startBtn, Tema.HIJAU);
        Tema.tombol(nextBtn, Tema.BIRU);
        Tema.tombol(autoBtn, Tema.ORANYE);

        nextBtn.setEnabled(false);
        timer = new Timer(JEDA, this);
        startBtn.addActionListener(this);
        nextBtn.addActionListener(this);
        autoBtn.addActionListener(this);
        kiriBox.addActionListener(this);
        kananBox.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {
        Object sumber = e.getSource();
        if (sumber == startBtn) {
            start();
        } else if (sumber == nextBtn || sumber == timer) {
            next();
        } else if (sumber == autoBtn) {
            toggleAuto();
        } else if (sumber == kiriBox || sumber == kananBox) {
            reset();
        }
    }

    private JPanel buatKolom(BarPanel bar, JLabel stat) {
        JPanel kolom = new JPanel(new BorderLayout());
        kolom.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        kolom.add(bar, BorderLayout.CENTER);
        kolom.add(stat, BorderLayout.SOUTH);
        return kolom;
    }

    private Step[] jalankan(int pilihan, String[] data) {
        if (pilihan == 1) return SelectionSort.generate(data);
        if (pilihan == 2) return InsertionSort.generate(data);
        return BubbleSort.generate(data);
    }

    private void start() {
        String error = Helper.cekInput(inputField.getText());
        if (error != null) {
            reset();
            infoLabel.setText(error);
            return;
        }
        String[] data = Helper.parseInput(inputField.getText());
        timer.stop();
        kiriSteps = jalankan(kiriBox.getSelectedIndex(), data);
        kananSteps = jalankan(kananBox.getSelectedIndex(), data);
        kiriNo = 0;
        kananNo = 0;
        kiriBar.setAlgoritma(kiriBox.getSelectedIndex());
        kananBar.setAlgoritma(kananBox.getSelectedIndex());
        nextBtn.setEnabled(true);
        tampilkan();
        timer.start();
        autoBtn.setText("Pause");
    }

    private void reset() {
        timer.stop();
        autoBtn.setText("Auto Play");
        kiriSteps = new Step[0];
        kananSteps = new Step[0];
        kiriNo = 0;
        kananNo = 0;
        nextBtn.setEnabled(false);
        kiriBar.setStep(null);
        kananBar.setStep(null);
        kiriStat.setText(" ");
        kananStat.setText(" ");
        infoLabel.setText("Pilih dua algoritma, isi data, lalu klik Mulai.");
    }

    // Kedua sisi maju serentak; sisi yang lebih singkat berhenti lebih dulu di langkah akhirnya
    private void next() {
        if (kiriNo < kiriSteps.length - 1) kiriNo++;
        if (kananNo < kananSteps.length - 1) kananNo++;
        tampilkan();
        if (kiriNo >= kiriSteps.length - 1 && kananNo >= kananSteps.length - 1) {
            timer.stop();
            autoBtn.setText("Auto Play");
            nextBtn.setEnabled(false);
            infoLabel.setText(kesimpulan());
        }
    }

    private void toggleAuto() {
        if (kiriSteps.length == 0) {
            start();
            return;
        }
        if (timer.isRunning()) {
            timer.stop();
            autoBtn.setText("Auto Play");
        } else {
            if (kiriNo >= kiriSteps.length - 1 && kananNo >= kananSteps.length - 1) {
                kiriNo = 0;
                kananNo = 0;
                nextBtn.setEnabled(true);
                tampilkan();
            }
            timer.start();
            autoBtn.setText("Pause");
        }
    }

    private void tampilkan() {
        kiriBar.setStep(kiriSteps[kiriNo]);
        kananBar.setStep(kananSteps[kananNo]);
        kiriStat.setText(statistik(kiriBox.getSelectedIndex(), kiriSteps, kiriNo));
        kananStat.setText(statistik(kananBox.getSelectedIndex(), kananSteps, kananNo));
        infoLabel.setText("Kiri: " + kiriSteps[kiriNo].text);
    }

    // Satu baris statistik: langkah berjalan dari total, plus total perbandingan dan penukaran
    private String statistik(int algo, Step[] steps, int no) {
        return "<html>" + NAMA[algo] + " - langkah " + no + "/" + (steps.length - 1)
            + "<br>Perbandingan: " + Helper.hitungPerbandingan(steps, algo)
            + " | Tukar/geser: " + Helper.hitungPenukaran(steps) + "</html>";
    }

    // Menyebut mana yang lebih sedikit langkahnya
    private String kesimpulan() {
        int kiri = kiriSteps.length - 1;
        int kanan = kananSteps.length - 1;
        String kiriNama = NAMA[kiriBox.getSelectedIndex()];
        String kananNama = NAMA[kananBox.getSelectedIndex()];
        if (kiri == kanan) {
            return "Selesai. Kedua algoritma sama-sama " + kiri + " langkah.";
        }
        if (kiri < kanan) {
            return "Selesai. " + kiriNama + " lebih sedikit langkah (" + kiri + " vs " + kanan + ").";
        }
        return "Selesai. " + kananNama + " lebih sedikit langkah (" + kanan + " vs " + kiri + ").";
    }
}
