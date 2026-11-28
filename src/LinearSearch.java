// Linear Search: cek satu per satu dari kiri, catat tiap langkah
public class LinearSearch {

    static SearchStep[] generate(String[] data, String target) {
        int n = data.length;
        // maksimum: 1 (awal) + n (pengecekan) + 1 (tidak ditemukan)
        SearchStep[] steps = new SearchStep[n + 2];
        int count = 0;
        steps[count++] = new SearchStep(data, -1, -1, -1, false, "Mencari " + target + " dari kiri ke kanan.");

        boolean ketemu = false;
        for (int i = 0; i < n && !ketemu; i++) {
            if (Helper.bandingkan(data[i], target) == 0) {
                ketemu = true;
                steps[count++] = new SearchStep(data, -1, i, -1, true,
                    "Cek posisi " + i + ": " + data[i] + " sama dengan " + target + ". Ditemukan!");
            } else {
                steps[count++] = new SearchStep(data, -1, i, -1, false,
                    "Cek posisi " + i + ": " + data[i] + " bukan " + target + ", lanjut ke kanan.");
            }
        }
        if (!ketemu) {
            steps[count++] = new SearchStep(data, -1, -1, -1, false,
                "Semua data sudah dicek. " + target + " tidak ditemukan.");
        }
        // potong ke jumlah langkah sebenarnya (berhenti lebih awal jika ketemu)
        SearchStep[] hasil = new SearchStep[count];
        System.arraycopy(steps, 0, hasil, 0, count);
        return hasil;
    }
}
