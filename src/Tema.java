import javax.swing.*;
import java.awt.*;

// Semua warna aplikasi di satu tempat, jadi mengganti tema cukup mengubah file ini
public class Tema {
    static final Color BIRU = new Color(33, 150, 243);     // utama: judul, bar normal
    static final Color ORANYE = new Color(255, 152, 0);    // pendamping: tombol Auto Play
    static final Color KUNING = new Color(255, 213, 79);   // sedang dibandingkan
    static final Color MERAH = new Color(239, 83, 80);     // ditukar / salah
    static final Color HIJAU = new Color(102, 187, 106);   // terurut / benar / tombol Mulai
    static final Color ABU = new Color(224, 224, 224);     // dibuang / kosong
    static final Color ABU_TUA = new Color(120, 144, 156); // tombol sekunder
    static final Color KREM = new Color(255, 253, 245);    // latar
    static final Color TEKS = new Color(38, 50, 56);       // teks

    // Dipanggil sekali di awal, sebelum komponen dibuat, agar semua komponen ikut berwarna
    static void pasang() {
        UIManager.put("Panel.background", KREM);
        UIManager.put("Label.foreground", TEKS);
        UIManager.put("TextArea.foreground", TEKS);
        UIManager.put("TextField.foreground", TEKS);
    }

    // Mewarnai tombol: latar berwarna, teks putih
    static void tombol(JButton b, Color warna) {
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
    }
}
