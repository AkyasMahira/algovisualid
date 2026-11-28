import javax.swing.*;
import java.awt.*;

// Panel modul Stack/Queue: dibuat manual dari array berkapasitas tetap
public class StackQueuePanel extends JPanel {
    private static final int KAPASITAS = 8;

    private JComboBox<String> modeBox = new JComboBox<>(new String[]{"Stack (LIFO)", "Queue (FIFO)"});
    private JTextField inputField = new JTextField("5", 8);
    private JButton tambahBtn = new JButton("Push");
    private JButton hapusBtn = new JButton("Pop");
    private JButton resetBtn = new JButton("Reset");
    private JLabel infoLabel = new JLabel("Isi nilai lalu klik Push.");
    private Canvas canvas = new Canvas();

    // Stack: isi[0..top-1], top = jumlah elemen
    // Queue (melingkar): depan = indeks elemen terdepan, jumlah = banyak elemen,
    // elemen baru masuk di indeks (depan + jumlah) % KAPASITAS
    private String[] isi = new String[KAPASITAS];
    private int top = 0;
    private int depan = 0;
    private int jumlah = 0;

    public StackQueuePanel() {
        setLayout(new BorderLayout(5, 5));

        JPanel atas = new JPanel();
        atas.add(new JLabel("Struktur:"));
        atas.add(modeBox);
        atas.add(new JLabel("Nilai:"));
        atas.add(inputField);
        atas.add(tambahBtn);
        atas.add(hapusBtn);
        atas.add(resetBtn);
        add(atas, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(infoLabel, BorderLayout.SOUTH);

        tambahBtn.addActionListener(e -> tambah());
        hapusBtn.addActionListener(e -> hapus());
        resetBtn.addActionListener(e -> reset("Dikosongkan. Kapasitas " + KAPASITAS + " elemen."));
        modeBox.addActionListener(e -> {
            boolean stack = modeBox.getSelectedIndex() == 0;
            tambahBtn.setText(stack ? "Push" : "Enqueue");
            hapusBtn.setText(stack ? "Pop" : "Dequeue");
            reset("Struktur diganti, data dikosongkan.");
        });
    }

    private boolean modeStack() {
        return modeBox.getSelectedIndex() == 0;
    }

    private void reset(String pesan) {
        isi = new String[KAPASITAS];
        top = 0;
        depan = 0;
        jumlah = 0;
        infoLabel.setText(pesan);
        canvas.repaint();
    }

    // Push (Stack) atau Enqueue (Queue)
    private void tambah() {
        String nilai = inputField.getText().trim();
        if (nilai.equals("") || nilai.indexOf(',') >= 0 || nilai.indexOf(' ') >= 0
                || nilai.length() > Helper.MAKS_PANJANG) {
            infoLabel.setText("Nilai harus satu kata tanpa koma/spasi, maksimal " + Helper.MAKS_PANJANG + " karakter.");
            return;
        }
        if (modeStack()) {
            if (top == KAPASITAS) {
                infoLabel.setText("Stack PENUH (overflow)! " + nilai + " tidak bisa di-push.");
                return;
            }
            isi[top] = nilai;
            top++;
            infoLabel.setText("Push " + nilai + ": masuk di atas tumpukan (top = " + (top - 1) + ").");
        } else {
            if (jumlah == KAPASITAS) {
                infoLabel.setText("Queue PENUH (overflow)! " + nilai + " tidak bisa di-enqueue.");
                return;
            }
            isi[(depan + jumlah) % KAPASITAS] = nilai;
            jumlah++;
            infoLabel.setText("Enqueue " + nilai + ": masuk di belakang antrian.");
        }
        canvas.repaint();
    }

    // Pop (Stack) atau Dequeue (Queue)
    private void hapus() {
        if (modeStack()) {
            if (top == 0) {
                infoLabel.setText("Stack KOSONG (underflow)! Tidak ada yang bisa di-pop.");
                return;
            }
            top--;
            String nilai = isi[top];
            isi[top] = null;
            infoLabel.setText("Pop " + nilai + ": elemen paling atas keluar (yang terakhir masuk).");
        } else {
            if (jumlah == 0) {
                infoLabel.setText("Queue KOSONG (underflow)! Tidak ada yang bisa di-dequeue.");
                return;
            }
            String nilai = isi[depan];
            isi[depan] = null;
            depan = (depan + 1) % KAPASITAS;
            jumlah--;
            infoLabel.setText("Dequeue " + nilai + ": elemen terdepan keluar (yang pertama masuk).");
        }
        canvas.repaint();
    }

    // Menggambar KAPASITAS kotak; kotak berisi diwarnai, penanda top/depan/belakang di bawahnya
    private class Canvas extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setFont(new Font("SansSerif", Font.BOLD, 20)); // teks di gambar
            int w = getWidth() / KAPASITAS;
            int y = getHeight() / 2 - 25;
            for (int i = 0; i < KAPASITAS; i++) {
                if (isi[i] != null) g.setColor(new Color(100, 150, 220));
                else g.setColor(new Color(225, 225, 225));
                g.fillRect(i * w + 4, y, w - 8, 50);
                g.setColor(Color.BLACK);
                g.drawRect(i * w + 4, y, w - 8, 50);
                if (isi[i] != null) g.drawString(isi[i], i * w + w / 2 - 6, y + 30);
                g.drawString("" + i, i * w + w / 2 - 3, y - 6);

                String tanda = "";
                if (modeStack()) {
                    if (top > 0 && i == top - 1) tanda = "top";
                } else if (jumlah > 0) {
                    if (i == depan) tanda = "depan";
                    if (i == (depan + jumlah - 1) % KAPASITAS) tanda = tanda + " belakang";
                }
                g.drawString(tanda, i * w + 6, y + 70);
            }
            g.drawString("Terisi: " + (modeStack() ? top : jumlah) + " / " + KAPASITAS, 10, getHeight() - 10);
        }
    }
}
