// Menjalankan Insertion Sort sekali, mencatat setiap langkah ke array
public class InsertionSort {

    static Step[] generate(String[] input) {
        String[] data = input.clone();
        int n = data.length;
        // Ukuran maksimum: 1 (awal) + n(n-1)/2 (geser) + (n-1) (sisip) + 1 (selesai)
        Step[] steps = new Step[n * (n - 1) / 2 + (n - 1) + 2];
        int count = 0;
        steps[count++] = new Step(data, -1, -1, false, n, -1, "Data awal. Tekan Next Step untuk memulai.");

        for (int i = 1; i < n; i++) {
            String key = data[i];
            int j = i - 1;
            // geser ke kanan selama elemen kiri lebih besar dari kunci
            while (j >= 0 && Helper.bandingkan(data[j], key) > 0) {
                String text = Helper.explainInsertionShift(data[j], j, j + 1);
                data[j + 1] = data[j];
                steps[count++] = new Step(data, j, j + 1, true, n, i - 1, text);
                j--;
            }
            // taruh kunci di posisi yang benar
            String text = Helper.explainInsertionPlace(key, j + 1);
            data[j + 1] = key;
            steps[count++] = new Step(data, -1, -1, false, n, i, text);
        }
        steps[count++] = new Step(data, -1, -1, false, n, n - 1, "Selesai! Semua data sudah terurut.");

        // potong array ke jumlah langkah yang benar-benar terpakai
        Step[] result = new Step[count];
        System.arraycopy(steps, 0, result, 0, count);
        return result;
    }
}
