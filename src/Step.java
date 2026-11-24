// Satu langkah animasi: kondisi array + penjelasan
public class Step {
    String[] data;   // salinan array (angka atau teks) pada langkah ini
    int a, b;        // indeks yang sedang dibandingkan (-1 jika tidak ada)
    boolean swapped; // apakah ditukar
    int sortedFrom;  // indeks mulai bagian terurut di kanan (dipakai Bubble Sort)
    int sortedTo;    // indeks akhir bagian terurut di kiri (dipakai Selection/Insertion Sort)
    String text;     // penjelasan Bahasa Indonesia

    Step(String[] data, int a, int b, boolean swapped, int sortedFrom, int sortedTo, String text) {
        this.data = data.clone();
        this.a = a;
        this.b = b;
        this.swapped = swapped;
        this.sortedFrom = sortedFrom;
        this.sortedTo = sortedTo;
        this.text = text;
    }
}
