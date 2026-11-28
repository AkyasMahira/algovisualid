// Satu soal kuis: pertanyaan, pilihan, jawaban benar, dan penjelasan alasannya
public class Soal {
    String pertanyaan;
    String[] pilihan;
    String jawaban;     // salah satu isi pilihan; dicek dengan equals()
    String penjelasan;

    Soal(String pertanyaan, String[] pilihan, String jawaban, String penjelasan) {
        this.pertanyaan = pertanyaan;
        this.pilihan = pilihan;
        this.jawaban = jawaban;
        this.penjelasan = penjelasan;
    }
}
