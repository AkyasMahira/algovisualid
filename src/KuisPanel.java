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
    private JProgressBar progres = new JProgressBar(0, Kuis.JUMLAH_SOAL); // soal yang sudah dijawab
    private Font fontBiasa; // font soal normal, disimpan agar bisa dikembalikan setelah skor besar

    private int nomor = 0;      // soal ke berapa (0..4)
    private int skor = 0;
    private Soal soal = null;
    private boolean sudahJawab = false;
    private boolean selesai = false;

    public KuisPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD));
        progres.setForeground(Tema.HIJAU);
        JPanel atas = new JPanel(new BorderLayout(5, 5));
        atas.add(statusLabel, BorderLayout.NORTH);
        atas.add(progres, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);

        soalArea.setEditable(false);
        soalArea.setLineWrap(true);
        soalArea.setWrapStyleWord(true);
        hasilArea.setEditable(false);
        hasilArea.setLineWrap(true);
        hasilArea.setWrapStyleWord(true);
        fontBiasa = soalArea.getFont();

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
        progres.setValue(0);
        soalArea.setFont(fontBiasa);
        hasilArea.setBackground(Color.WHITE);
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
            Tema.tombol(pilihBtn[i], Tema.BIRU); // kembalikan warna setelah soal sebelumnya
        }
    }

    private void tampilSoal() {
        soal = Kuis.buatSoal(nomor);
        sudahJawab = false;
        progres.setValue(nomor);
        hasilArea.setBackground(Color.WHITE);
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
            hasilArea.setBackground(new Color(232, 245, 233)); // hijau sangat muda
        } else {
            umpan = "SALAH. Jawaban yang benar: " + soal.jawaban + ".\n";
            hasilArea.setBackground(new Color(255, 235, 238)); // merah muda
        }
        hasilArea.setText(umpan + soal.penjelasan);
        progres.setValue(nomor + 1);
        statusLabel.setText("Soal " + (nomor + 1) + " / " + Kuis.JUMLAH_SOAL + "   |   Skor: " + skor);
        // warnai tombol: jawaban benar hijau, pilihan pemain yang salah merah, sisanya abu
        for (int i = 0; i < pilihBtn.length; i++) {
            String teks = pilihBtn[i].getText();
            if (teks.equals(soal.jawaban)) {
                Tema.tombol(pilihBtn[i], Tema.HIJAU);
            } else if (teks.equals(pilihan)) {
                Tema.tombol(pilihBtn[i], Tema.MERAH);
            } else {
                Tema.tombol(pilihBtn[i], Tema.ABU_TUA);
            }
            // tombol tidak dinonaktifkan agar teks putihnya tetap terbaca;
            // jawaban ganda dicegah oleh "if (sudahJawab) return;" di atas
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
        progres.setValue(Kuis.JUMLAH_SOAL);
        hasilArea.setBackground(Color.WHITE);
        soalArea.setFont(fontBiasa.deriveFont(Font.BOLD, 40f)); // skor tampil besar
        soalArea.setText("Skor akhir: " + skor + " / " + maks + "\n" + pesan);
        hasilArea.setText("");
        aturTombol(false, null);
        soal = null;
        lanjutBtn.setText("Main Lagi");
    }
}
