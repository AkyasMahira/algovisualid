import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// Panel modul Searching: Linear dan Binary Search
public class SearchingPanel extends JPanel implements ActionListener {
    private JComboBox<String> algoBox = new JComboBox<>(new String[]{"Linear Search", "Binary Search"});
    private JTextField inputField = new JTextField("7,2,9,4,1,6", 16);
    private JTextField targetField = new JTextField("4", 6);
    private JLabel infoLabel = new JLabel("Masukkan data dan target, lalu klik Mulai.");
    private JLabel counterLabel = new JLabel("Langkah: 0");
    private JButton startBtn = new JButton("Mulai");
    private JButton nextBtn = new JButton("Next Step");
    private JButton autoBtn = new JButton("Auto Play");
    private SearchCanvas canvas = new SearchCanvas();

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

        Tema.tombol(startBtn, Tema.HIJAU);
        Tema.tombol(nextBtn, Tema.BIRU);
        Tema.tombol(autoBtn, Tema.ORANYE);

        nextBtn.setEnabled(false);
        timer = new Timer(JEDA, this);

        startBtn.addActionListener(this);
        nextBtn.addActionListener(this);
        autoBtn.addActionListener(this);
        algoBox.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {
        Object sumber = e.getSource();
        if (sumber == startBtn) {
            start();
        } else if (sumber == nextBtn || sumber == timer) {
            next();
        } else if (sumber == autoBtn) {
            toggleAuto();
        } else if (sumber == algoBox) {
            reset();
            infoLabel.setText("Algoritma dipilih. Klik Mulai untuk menjalankan.");
        }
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
        canvas.setStep(null);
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
        canvas.setStep(steps[current]);
    }
}
