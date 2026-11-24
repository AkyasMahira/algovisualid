// Menjalankan Selection Sort sekali, mencatat setiap langkah ke array
public class SelectionSort {

    static Step[] generate(String[] input) {
        String[] data = input.clone();
        int n = data.length;
        // Ukuran maksimum: 1 (awal) + n(n-1)/2 (perbandingan) + (n-1) (penukaran) + 1 (selesai)
        Step[] steps = new Step[n * (n - 1) / 2 + (n - 1) + 2];
        int count = 0;
        steps[count++] = new Step(data, -1, -1, false, n, -1, "Data awal. Tekan Next Step untuk memulai.");

        for (int i = 0; i < n - 1; i++) {
            int min = i;
            for (int j = i + 1; j < n; j++) {
                boolean lebihKecil = Helper.bandingkan(data[j], data[min]) < 0;
                String text = Helper.explainSelection(data[min], data[j], lebihKecil);
                // sorot posisi minimum sementara (min) dan kandidat (j)
                steps[count++] = new Step(data, min, j, false, n, i - 1, text);
                if (lebihKecil) {
                    min = j;
                }
            }
            // tukar kalau minimum bukan di posisi i
            if (min != i) {
                String text = Helper.explainSelectionSwap(data[i], data[min], i, min);
                String temp = data[i];
                data[i] = data[min];
                data[min] = temp;
                steps[count++] = new Step(data, i, min, true, n, i - 1, text);
            }
        }
        steps[count++] = new Step(data, -1, -1, false, n, n - 1, "Selesai! Semua data sudah terurut.");

        // potong array ke jumlah langkah yang benar-benar terpakai
        Step[] result = new Step[count];
        System.arraycopy(steps, 0, result, 0, count);
        return result;
    }
}
