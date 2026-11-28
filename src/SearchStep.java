// Satu langkah pencarian: kondisi data + batas pencarian + penjelasan
// (dibuat terpisah dari Step supaya Step milik Sorting tidak diubah)
public class SearchStep {
    String[] data;   // salinan array pada langkah ini
    int low, mid, high; // batas pencarian dan indeks yang dicek (-1 jika tidak dipakai, mis. Linear Search)
    boolean found;   // true jika target ditemukan di indeks mid
    String text;     // penjelasan Bahasa Indonesia

    SearchStep(String[] data, int low, int mid, int high, boolean found, String text) {
        this.data = data.clone();
        this.low = low;
        this.mid = mid;
        this.high = high;
        this.found = found;
        this.text = text;
    }
}
