import javax.swing.*;
import java.awt.*;

// Panel modul Sorting: input, kontrol, gambar bar, penjelasan
public class SortingPanel extends JPanel {
    private JComboBox<String> algoBox = new JComboBox<>(new String[]{"Bubble Sort", "Selection Sort", "Insertion Sort"});
    private JComboBox<String> speedBox = new JComboBox<>(new String[]{"Cepat", "Normal", "Lambat"});
    private JTextField inputField = new JTextField("5,3,8,1,9,2", 20);
    private JLabel infoLabel = new JLabel("Masukkan angka atau huruf dipisah koma, lalu klik Mulai.");
    private JLabel counterLabel = new JLabel("Langkah: 0");
    private JButton startBtn = new JButton("Mulai");
    private JButton nextBtn = new JButton("Next Step");
    private JButton autoBtn = new JButton("Auto Play");
    private JTextArea teoriArea = new JTextArea(Helper.penjelasanAlgoritma(0));
    private Canvas canvas = new Canvas();

    private static final int JEDA_CEPAT = 400;
    private static final int JEDA_NORMAL = 800;
    private static final int JEDA_LAMBAT = 1500;
    private Step[] steps = new Step[0];
    private int current = 0;
    private Timer timer;

    public SortingPanel() {
        setLayout(new BorderLayout(5, 5));

        JPanel top = new JPanel();
        top.add(new JLabel("Algoritma:"));
        top.add(algoBox);
        top.add(new JLabel("Data:"));
        top.add(inputField);
        top.add(startBtn);
        top.add(nextBtn);
        top.add(autoBtn);
        top.add(new JLabel("Kecepatan:"));
        top.add(speedBox);
        add(top, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.add(infoLabel);
        bottom.add(counterLabel);

        // panel bawah: label langkah + area teori algoritma yang bisa digulir
        teoriArea.setEditable(false);
        teoriArea.setLineWrap(true);
        teoriArea.setWrapStyleWord(true);
        JScrollPane teoriScroll = new JScrollPane(teoriArea);
        teoriScroll.setPreferredSize(new Dimension(100, 150)); // batasi tinggi agar bar tetap lega
        JPanel south = new JPanel(new BorderLayout(3, 3));
        south.add(bottom, BorderLayout.NORTH);
        south.add(teoriScroll, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        nextBtn.setEnabled(false);
        // Auto Play aktif sejak awal; kalau data belum diproses, toggleAuto() akan memanggil start() dulu
        autoBtn.setEnabled(true);

        startBtn.addActionListener(e -> start());
        nextBtn.addActionListener(e -> next());
        autoBtn.addActionListener(e -> toggleAuto());
        // ganti algoritma = mulai ulang visualisasi agar bar tidak menampilkan hasil algoritma lama
        algoBox.addActionListener(e -> {
            resetVisualisasi();
            // teori di bawah ikut berganti sesuai algoritma yang dipilih
            teoriArea.setText(Helper.penjelasanAlgoritma(algoBox.getSelectedIndex()));
            infoLabel.setText("Algoritma dipilih. Klik Mulai untuk menjalankan.");
        });
        // ganti kecepatan = langsung terapkan jeda baru ke timer
        speedBox.addActionListener(e -> timer.setDelay(jedaTerpilih()));
        // "Normal" jadi kecepatan awal (timer dibuat dulu agar listener di atas aman)
        timer = new Timer(jedaTerpilih(), e -> next());
        speedBox.setSelectedItem("Normal");
        timer.setDelay(jedaTerpilih());
    }

    // Mengubah pilihan kecepatan menjadi jeda dalam milidetik
    private int jedaTerpilih() {
        String pilihan = (String) speedBox.getSelectedItem();
        if ("Cepat".equals(pilihan)) return JEDA_CEPAT;
        if ("Lambat".equals(pilihan)) return JEDA_LAMBAT;
        return JEDA_NORMAL;
    }

    // Tombol Mulai langsung menjalankan sorting otomatis (Next Step tetap untuk maju manual)
    private void start() {
        String error = Helper.cekInput(inputField.getText());
        if (error != null) {
            resetVisualisasi();
            infoLabel.setText(error);
            return;
        }
        String[] data = Helper.parseInput(inputField.getText());
        timer.stop();
        int pilihan = algoBox.getSelectedIndex();
        if (pilihan == 1) {
            steps = SelectionSort.generate(data);
        } else if (pilihan == 2) {
            steps = InsertionSort.generate(data);
        } else {
            steps = BubbleSort.generate(data);
        }
        current = 0;
        nextBtn.setEnabled(true);
        autoBtn.setEnabled(true);
        tampilkanLangkah();
        // langsung mainkan dari langkah 0 memakai kecepatan yang dipilih
        timer.setDelay(jedaTerpilih());
        timer.start();
        autoBtn.setText("Pause");
    }

    // Mengosongkan tampilan; Auto Play tetap aktif agar bisa langsung dipakai
    private void resetVisualisasi() {
        timer.stop();
        autoBtn.setText("Auto Play");
        steps = new Step[0];
        current = 0;
        nextBtn.setEnabled(false);
        autoBtn.setEnabled(true);
        counterLabel.setText("Langkah: 0");
        canvas.repaint();
    }

    private void next() {
        if (current < steps.length - 1) {
            current++;
            tampilkanLangkah();
        }
        if (current >= steps.length - 1) {
            // berhenti di akhir, tapi Auto Play tetap aktif supaya bisa diputar ulang
            timer.stop();
            autoBtn.setText("Auto Play");
            nextBtn.setEnabled(false);
        }
    }

    private void toggleAuto() {
        // kalau data belum diproses (steps kosong), jalankan start() dulu;
        // kalau input tetap tidak valid, start() sudah menampilkan pesan error dan Auto dihentikan.
        if (steps.length == 0) {
            start();
            if (steps.length == 0) {
                return;
            }
        }
        if (timer.isRunning()) {
            timer.stop();
            autoBtn.setText("Auto Play");
        } else {
            // kalau sudah di langkah terakhir, mulai lagi dari awal
            if (current >= steps.length - 1) {
                current = 0;
                tampilkanLangkah();
            }
            timer.setDelay(jedaTerpilih());
            timer.start();
            autoBtn.setText("Pause");
        }
    }

    private void tampilkanLangkah() {
        infoLabel.setText(steps[current].text);
        counterLabel.setText("Langkah: " + current + " / " + (steps.length - 1));
        canvas.repaint();
    }

    // Menggambar bar array
    private class Canvas extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setFont(new Font("SansSerif", Font.BOLD, 20)); // teks di gambar
            if (steps.length == 0) return;
            Step s = steps[current];
            int n = s.data.length;
            int w = getWidth() / n;
            for (int i = 0; i < n; i++) {
                // tinggi bar = urutan nilai (1 = terkecil), jadi angka dan huruf sama-sama bisa digambar
                int urutan = 1;
                for (int k = 0; k < n; k++) {
                    if (Helper.bandingkan(s.data[k], s.data[i]) < 0) urutan++;
                }
                int h = urutan * (getHeight() - 40) / n;
                if (i >= s.sortedFrom || i <= s.sortedTo) g.setColor(new Color(120, 200, 120)); // terurut (kanan untuk Bubble, kiri untuk Selection/Insertion)
                else if (i == s.a || i == s.b) g.setColor(s.swapped ? new Color(230, 90, 90) : new Color(240, 200, 60));
                else g.setColor(new Color(100, 150, 220));
                g.fillRect(i * w + 4, getHeight() - h - 20, w - 8, h);
                g.setColor(Color.BLACK);
                g.drawString(s.data[i], i * w + w / 2 - 6, getHeight() - 5);
            }
        }
    }
}
