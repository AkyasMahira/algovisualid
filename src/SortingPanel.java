import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// Panel modul Sorting: input, kontrol, gambar bar, penjelasan
// "implements ActionListener": semua klik tombol/dropdown/timer masuk ke actionPerformed
public class SortingPanel extends JPanel implements ActionListener {
    private JComboBox<String> algoBox = new JComboBox<>(new String[]{"Bubble Sort", "Selection Sort", "Insertion Sort"});
    private JComboBox<String> speedBox = new JComboBox<>(new String[]{"Cepat", "Normal", "Lambat"});
    private JTextField inputField = new JTextField("5,3,8,1,9,2", 20);
    private JLabel infoLabel = new JLabel("Masukkan angka atau huruf dipisah koma, lalu klik Mulai.");
    private JLabel counterLabel = new JLabel("Langkah: 0");
    private JButton startBtn = new JButton("Mulai");
    private JButton nextBtn = new JButton("Next Step");
    private JButton autoBtn = new JButton("Auto Play");
    private JTextArea teoriArea = new JTextArea(Helper.penjelasanAlgoritma(0));
    private BarPanel canvas = new BarPanel();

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

        Tema.tombol(startBtn, Tema.HIJAU);
        Tema.tombol(nextBtn, Tema.BIRU);
        Tema.tombol(autoBtn, Tema.ORANYE);

        nextBtn.setEnabled(false);

        // pilih "Normal" dulu, baru buat timer dan pasang listener
        speedBox.setSelectedItem("Normal");
        timer = new Timer(jedaTerpilih(), this); // timer memanggil actionPerformed tiap jeda

        startBtn.addActionListener(this);
        nextBtn.addActionListener(this);
        autoBtn.addActionListener(this);
        algoBox.addActionListener(this);
        speedBox.addActionListener(this);
    }

    // Satu pintu untuk semua kejadian; e.getSource() memberi tahu komponen mana yang memicu
    public void actionPerformed(ActionEvent e) {
        Object sumber = e.getSource();
        if (sumber == startBtn) {
            start();
        } else if (sumber == nextBtn || sumber == timer) {
            next();
        } else if (sumber == autoBtn) {
            toggleAuto();
        } else if (sumber == algoBox) {
            // ganti algoritma = mulai ulang visualisasi, teori ikut berganti
            resetVisualisasi();
            teoriArea.setText(Helper.penjelasanAlgoritma(algoBox.getSelectedIndex()));
            infoLabel.setText("Algoritma dipilih. Klik Mulai untuk menjalankan.");
        } else if (sumber == speedBox) {
            timer.setDelay(jedaTerpilih());
        }
    }

    // Mengubah pilihan kecepatan menjadi jeda dalam milidetik
    private int jedaTerpilih() {
        String pilihan = (String) speedBox.getSelectedItem();
        if (pilihan.equals("Cepat")) return JEDA_CEPAT;
        if (pilihan.equals("Lambat")) return JEDA_LAMBAT;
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
        canvas.setAlgoritma(pilihan); // agar penanda (j, min, ...) sesuai algoritma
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
        canvas.setStep(null);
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
                nextBtn.setEnabled(true);
            }
            timer.setDelay(jedaTerpilih());
            timer.start();
            autoBtn.setText("Pause");
        }
    }

    private void tampilkanLangkah() {
        infoLabel.setText(steps[current].text);
        counterLabel.setText("Langkah: " + current + " / " + (steps.length - 1));
        canvas.setStep(steps[current]);
    }
}
