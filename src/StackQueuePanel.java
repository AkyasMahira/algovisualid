import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// Panel modul Stack/Queue: dibuat manual dari array berkapasitas tetap
public class StackQueuePanel extends JPanel implements ActionListener {
    private static final int KAPASITAS = 8;

    private JComboBox<String> modeBox = new JComboBox<>(new String[]{"Stack (LIFO)", "Queue (FIFO)"});
    private JTextField inputField = new JTextField("5", 8);
    private JButton tambahBtn = new JButton("Push");
    private JButton hapusBtn = new JButton("Pop");
    private JButton resetBtn = new JButton("Reset");
    private JLabel infoLabel = new JLabel("Isi nilai lalu klik Push.");
    private StackQueueCanvas canvas = new StackQueueCanvas();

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

        Tema.tombol(tambahBtn, Tema.HIJAU);
        Tema.tombol(hapusBtn, Tema.MERAH);
        Tema.tombol(resetBtn, Tema.ABU_TUA);

        tambahBtn.addActionListener(this);
        hapusBtn.addActionListener(this);
        resetBtn.addActionListener(this);
        modeBox.addActionListener(this);
        gambarUlang();
    }

    public void actionPerformed(ActionEvent e) {
        Object sumber = e.getSource();
        if (sumber == tambahBtn) {
            tambah();
        } else if (sumber == hapusBtn) {
            hapus();
        } else if (sumber == resetBtn) {
            reset("Dikosongkan. Kapasitas " + KAPASITAS + " elemen.");
        } else if (sumber == modeBox) {
            // ganti nama tombol sesuai struktur, lalu kosongkan data
            if (modeStack()) {
                tambahBtn.setText("Push");
                hapusBtn.setText("Pop");
            } else {
                tambahBtn.setText("Enqueue");
                hapusBtn.setText("Dequeue");
            }
            reset("Struktur diganti, data dikosongkan.");
        }
    }

    private boolean modeStack() {
        return modeBox.getSelectedIndex() == 0;
    }

    // Mengirim isi terbaru ke gambar
    private void gambarUlang() {
        canvas.setData(isi, top, depan, jumlah, modeStack());
    }

    private void reset(String pesan) {
        isi = new String[KAPASITAS];
        top = 0;
        depan = 0;
        jumlah = 0;
        infoLabel.setText(pesan);
        gambarUlang();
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
        gambarUlang();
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
        gambarUlang();
    }
}
