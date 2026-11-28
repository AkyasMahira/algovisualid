import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// Mode Kuis: 5 soal per sesi, +10 poin tiap jawaban benar, selalu ada penjelasan
public class KuisPanel extends JPanel implements ActionListener {
    private JLabel statusLabel = new JLabel(" ");
    private JTextArea soalArea = new JTextArea();
    private JButton[] pilihBtn = new JButton[3];
    private JTextArea hasilArea = new JTextArea();
    private JButton lanjutBtn = new JButton("Mulai Kuis");

    private int nomor = 0;      // soal ke berapa (0..4)
    private int skor = 0;
    private Soal soal = null;
    private boolean sudahJawab = false;
    private boolean selesai = false;

    public KuisPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        add(statusLabel, BorderLayout.NORTH);

        soalArea.setEditable(false);
        soalArea.setLineWrap(true);
        soalArea.setWrapStyleWord(true);
        hasilArea.setEditable(false);
        hasilArea.setLineWrap(true);
        hasilArea.setWrapStyleWord(true);

        JPanel tombol = new JPanel(new GridLayout(3, 1, 5, 5));
        for (int i = 0; i < pilihBtn.length; i++) {
            pilihBtn[i] = new JButton("-");
            Tema.tombol(pilihBtn[i], Tema.BIRU);
            pilihBtn[i].addActionListener(this);
            tombol.add(pilihBtn[i]);
        }

        JPanel tengah = new JPanel(new GridLayout(3, 1, 5, 5));
        tengah.add(new JScrollPane(soalArea));
        tengah.add(tombol);
        tengah.add(new JScrollPane(hasilArea));
        add(tengah, BorderLayout.CENTER);

        Tema.tombol(lanjutBtn, Tema.HIJAU);
        lanjutBtn.addActionListener(this);
        add(lanjutBtn, BorderLayout.SOUTH);

        tampilAwal();
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == lanjutBtn) {
            lanjut();
            return;
        }
        // selain tombol lanjut, berarti salah satu tombol pilihan; teks tombol = jawaban pemain
        for (int i = 0; i < pilihBtn.length; i++) {
            if (e.getSource() == pilihBtn[i]) {
                jawab(pilihBtn[i].getText());
            }
        }
    }

    private void tampilAwal() {
        selesai = false;
        statusLabel.setText("Kuis AlgoVisual: " + Kuis.JUMLAH_SOAL + " soal, +" + Kuis.POIN + " poin tiap jawaban benar.");
        soalArea.setText("Tebak langkah berikutnya dari algoritma Sorting, Searching, dan Stack/Queue.\nKlik Mulai Kuis.");
        hasilArea.setText("");
        aturTombol(false, null);
        lanjutBtn.setText("Mulai Kuis");
    }

    // Tampilkan atau sembunyikan tombol pilihan
    private void aturTombol(boolean aktif, String[] pilihan) {
        for (int i = 0; i < pilihBtn.length; i++) {
            if (pilihan != null && i < pilihan.length) {
                pilihBtn[i].setText(pilihan[i]);
                pilihBtn[i].setVisible(true);
            } else {
                pilihBtn[i].setVisible(false);
            }
            pilihBtn[i].setEnabled(aktif);
        }
    }

    private void tampilSoal() {
        soal = Kuis.buatSoal(nomor);
        sudahJawab = false;
        statusLabel.setText("Soal " + (nomor + 1) + " / " + Kuis.JUMLAH_SOAL + "   |   Skor: " + skor);
        soalArea.setText(soal.pertanyaan);
        hasilArea.setText("Pilih jawabanmu.");
        aturTombol(true, soal.pilihan);
        lanjutBtn.setEnabled(false); // harus menjawab dulu
    }

    private void jawab(String pilihan) {
        if (sudahJawab) return;
        sudahJawab = true;
        String umpan;
        if (pilihan.equals(soal.jawaban)) {
            skor += Kuis.POIN;
            umpan = "BENAR! +" + Kuis.POIN + " poin.\n";
        } else {
            umpan = "SALAH. Jawaban yang benar: " + soal.jawaban + ".\n";
        }
        hasilArea.setText(umpan + soal.penjelasan);
        statusLabel.setText("Soal " + (nomor + 1) + " / " + Kuis.JUMLAH_SOAL + "   |   Skor: " + skor);
        for (int i = 0; i < pilihBtn.length; i++) {
            pilihBtn[i].setEnabled(false);
        }
        if (nomor == Kuis.JUMLAH_SOAL - 1) {
            lanjutBtn.setText("Lihat Skor");
        } else {
            lanjutBtn.setText("Soal Berikutnya");
        }
        lanjutBtn.setEnabled(true);
    }

    // Satu tombol untuk: mulai, soal berikutnya, lihat skor, dan main lagi
    private void lanjut() {
        if (selesai) {
            tampilAwal();
        } else if (soal == null) {
            mulaiSesi();
        } else if (nomor < Kuis.JUMLAH_SOAL - 1) {
            nomor++;
            tampilSoal();
        } else {
            tampilSkorAkhir();
        }
    }

    private void mulaiSesi() {
        nomor = 0;
        skor = 0;
        tampilSoal();
    }

    private void tampilSkorAkhir() {
        selesai = true;
        int maks = Kuis.JUMLAH_SOAL * Kuis.POIN;
        statusLabel.setText("Kuis selesai!");
        String pesan;
        if (skor == maks) pesan = "Sempurna!";
        else if (skor >= maks / 2) pesan = "Bagus, terus berlatih.";
        else pesan = "Coba lagi dan perhatikan penjelasannya.";
        soalArea.setText("Skor akhir: " + skor + " / " + maks + "\n" + pesan);
        hasilArea.setText("");
        aturTombol(false, null);
        soal = null;
        lanjutBtn.setText("Main Lagi");
    }
}
