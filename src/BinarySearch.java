// Binary Search: data HARUS sudah terurut. Setiap langkah membuang setengah data.
public class BinarySearch {

    static SearchStep[] generate(String[] data, String target) {
        int n = data.length;
        // jumlah pengecekan paling banyak sekitar log2(n), n + 2 pasti cukup
        SearchStep[] steps = new SearchStep[n + 2];
        int count = 0;
        int low = 0;
        int high = n - 1;
        steps[count++] = new SearchStep(data, low, -1, high, false, "Data terurut. Mencari " + target + " dengan membagi dua.");

        boolean ketemu = false;
        while (low <= high && !ketemu) {
            int mid = (low + high) / 2;
            int hasil = Helper.bandingkan(data[mid], target);
            if (hasil == 0) {
                ketemu = true;
                steps[count++] = new SearchStep(data, low, mid, high, true,
                    "Tengah = posisi " + mid + " (" + data[mid] + ") sama dengan " + target + ". Ditemukan!");
            } else if (hasil < 0) {
                steps[count++] = new SearchStep(data, low, mid, high, false,
                    "Tengah = posisi " + mid + " (" + data[mid] + ") lebih kecil dari " + target + ", cari di kanan.");
                low = mid + 1;
            } else {
                steps[count++] = new SearchStep(data, low, mid, high, false,
                    "Tengah = posisi " + mid + " (" + data[mid] + ") lebih besar dari " + target + ", cari di kiri.");
                high = mid - 1;
            }
        }
        if (!ketemu) {
            steps[count++] = new SearchStep(data, low, -1, high, false,
                "Rentang pencarian habis. " + target + " tidak ditemukan.");
        }
        SearchStep[] hasilAkhir = new SearchStep[count];
        System.arraycopy(steps, 0, hasilAkhir, 0, count);
        return hasilAkhir;
    }
}
