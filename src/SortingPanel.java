import javax.swing.*;
import java.awt.*;

// Panel modul Sorting: input, kontrol, gambar bar, penjelasan
public class SortingPanel extends JPanel {
    private JComboBox<String> algoBox = new JComboBox<>(new String[]{"Bubble Sort", "Selection Sort", "Insertion Sort"});
    private JTextField inputField = new JTextField("5,3,8,1,9,2", 20);
    private JLabel infoLabel = new JLabel("Masukkan angka atau huruf dipisah koma, lalu klik Mulai.");
    private JLabel counterLabel = new JLabel("Langkah: 0");
    private JButton startBtn = new JButton("Mulai");
    private JButton nextBtn = new JButton("Next Step");
    private JButton autoBtn = new JButton("Auto Play");
    private Canvas canvas = new Canvas();

    private static final int JEDA_AUTO = 1500; // ms per langkah saat Auto Play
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
        add(top, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.add(infoLabel);
        bottom.add(counterLabel);
        add(bottom, BorderLayout.SOUTH);

        nextBtn.setEnabled(false);
        autoBtn.setEnabled(false);

        startBtn.addActionListener(e -> start());
        nextBtn.addActionListener(e -> next());
        autoBtn.addActionListener(e -> toggleAuto());
        // ganti algoritma = mulai ulang visualisasi agar bar tidak menampilkan hasil algoritma lama
        algoBox.addActionListener(e -> {
            resetVisualisasi();
            infoLabel.setText("Algoritma dipilih. Klik Mulai untuk menjalankan.");
        });
        timer = new Timer(JEDA_AUTO, e -> next());
    }

    private void start() {
        String error = Helper.cekInput(inputField.getText());
        if (error != null) {
            resetVisualisasi();
            infoLabel.setText(error);
            return;
        }
        String[] data = Helper.parseInput(inputField.getText());
        timer.stop();
        autoBtn.setText("Auto Play");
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
    }

    // Mengosongkan tampilan dan menonaktifkan tombol (dipakai saat input tidak valid)
    private void resetVisualisasi() {
        timer.stop();
        autoBtn.setText("Auto Play");
        steps = new Step[0];
        current = 0;
        nextBtn.setEnabled(false);
        autoBtn.setEnabled(false);
        counterLabel.setText("Langkah: 0");
        canvas.repaint();
    }

    private void next() {
        if (current < steps.length - 1) {
            current++;
            tampilkanLangkah();
        }
        if (current >= steps.length - 1) {
            timer.stop();
            autoBtn.setText("Auto Play");
            nextBtn.setEnabled(false);
            autoBtn.setEnabled(false);
        }
    }

    private void toggleAuto() {
        if (timer.isRunning()) {
            timer.stop();
            autoBtn.setText("Auto Play");
        } else {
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
                g.drawString(s.data[i], i * w + w / 2 - 5, getHeight() - 5);
            }
        }
    }
}
