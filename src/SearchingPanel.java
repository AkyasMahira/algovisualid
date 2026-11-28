import javax.swing.*;
import java.awt.*;

// Panel modul Searching: Linear dan Binary Search
public class SearchingPanel extends JPanel {
    private JComboBox<String> algoBox = new JComboBox<>(new String[]{"Linear Search", "Binary Search"});
    private JTextField inputField = new JTextField("7,2,9,4,1,6", 16);
    private JTextField targetField = new JTextField("4", 6);
    private JLabel infoLabel = new JLabel("Masukkan data dan target, lalu klik Mulai.");
    private JLabel counterLabel = new JLabel("Langkah: 0");
    private JButton startBtn = new JButton("Mulai");
    private JButton nextBtn = new JButton("Next Step");
    private JButton autoBtn = new JButton("Auto Play");
    private Canvas canvas = new Canvas();

    private static final int JEDA = 1000;
    private SearchStep[] steps = new SearchStep[0];
    private int current = 0;
    private Timer timer;

    public SearchingPanel() {
        setLayout(new BorderLayout(5, 5));

        JPanel top = new JPanel();
        top.add(new JLabel("Algoritma:"));
        top.add(algoBox);
        top.add(new JLabel("Data:"));
        top.add(inputField);
        top.add(new JLabel("Cari:"));
        top.add(targetField);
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
        timer = new Timer(JEDA, e -> next());

        startBtn.addActionListener(e -> start());
        nextBtn.addActionListener(e -> next());
        autoBtn.addActionListener(e -> toggleAuto());
        algoBox.addActionListener(e -> {
            reset();
            infoLabel.setText("Algoritma dipilih. Klik Mulai untuk menjalankan.");
        });
    }

    private void start() {
        String error = Helper.cekInput(inputField.getText());
        if (error != null) {
            reset();
            infoLabel.setText(error);
            return;
        }
        String target = targetField.getText().trim();
        if (target.equals("") || target.indexOf(',') >= 0 || target.indexOf(' ') >= 0) {
            reset();
            infoLabel.setText("Target harus satu nilai tanpa koma/spasi. Contoh: 4");
            return;
        }
        String[] data = Helper.parseInput(inputField.getText());
        timer.stop();
        String awal = "";
        if (algoBox.getSelectedIndex() == 1) {
            // Binary Search wajib data terurut, jadi urutkan dulu
            Helper.urutkan(data);
            steps = BinarySearch.generate(data, target);
            awal = "(data diurutkan dulu agar Binary Search bisa dipakai) ";
        } else {
            steps = LinearSearch.generate(data, target);
        }
        current = 0;
        nextBtn.setEnabled(true);
        tampilkanLangkah();
        infoLabel.setText(awal + steps[0].text);
        timer.start();
        autoBtn.setText("Pause");
    }

    private void reset() {
        timer.stop();
        autoBtn.setText("Auto Play");
        steps = new SearchStep[0];
        current = 0;
        nextBtn.setEnabled(false);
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
        }
    }

    private void toggleAuto() {
        if (steps.length == 0) {
            start();
            return;
        }
        if (timer.isRunning()) {
            timer.stop();
            autoBtn.setText("Auto Play");
        } else {
            if (current >= steps.length - 1) {
                current = 0;
                tampilkanLangkah();
                nextBtn.setEnabled(true);
            }
            timer.start();
            autoBtn.setText("Pause");
        }
    }

    private void tampilkanLangkah() {
        infoLabel.setText(steps[current].text);
        // langkah 0 = data awal, sisanya = pengecekan
        counterLabel.setText("Langkah: " + current + " / " + (steps.length - 1));
        canvas.repaint();
    }

    // Menggambar kotak-kotak data, dengan penanda L (low), M (mid), H (high)
    private class Canvas extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setFont(new Font("SansSerif", Font.BOLD, 20)); // teks di gambar
            if (steps.length == 0) return;
            SearchStep s = steps[current];
            int n = s.data.length;
            int w = getWidth() / n;
            int y = getHeight() / 2 - 25;
            for (int i = 0; i < n; i++) {
                boolean dalamRentang = (s.low < 0) || (i >= s.low && i <= s.high);
                if (i == s.mid && s.found) g.setColor(new Color(120, 200, 120));
                else if (i == s.mid) g.setColor(new Color(240, 200, 60));
                else if (dalamRentang) g.setColor(new Color(100, 150, 220));
                else g.setColor(new Color(200, 200, 200)); // sudah dibuang dari pencarian
                g.fillRect(i * w + 4, y, w - 8, 50);
                g.setColor(Color.BLACK);
                g.drawString(s.data[i], i * w + w / 2 - 6, y + 30);
                g.drawString("" + i, i * w + w / 2 - 3, y - 6);

                // penanda di bawah kotak
                String tanda = "";
                if (i == s.low) tanda = tanda + "L";
                if (i == s.mid) tanda = tanda + "M";
                if (i == s.high) tanda = tanda + "H";
                g.drawString(tanda, i * w + w / 2 - 6, y + 70);
            }
        }
    }
}
