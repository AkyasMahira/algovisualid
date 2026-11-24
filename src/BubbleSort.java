// Menjalankan Bubble Sort sekali, mencatat setiap langkah ke array
public class BubbleSort {

    static Step[] generate(String[] input) {
        String[] data = input.clone();
        int n = data.length;
        // jumlah langkah = 1 (awal) + n(n-1)/2 (perbandingan) + 1 (selesai)
        Step[] steps = new Step[n * (n - 1) / 2 + 2];
        int count = 0;
        steps[count++] = new Step(data, -1, -1, false, n, -1, "Data awal. Tekan Next Step untuk memulai.");

        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                boolean swap = Helper.bandingkan(data[j], data[j + 1]) > 0;
                String text = Helper.explainCompare(data[j], data[j + 1]);
                if (swap) {
                    String temp = data[j];
                    data[j] = data[j + 1];
                    data[j + 1] = temp;
                }
                // Bubble Sort: bagian terurut ada di kanan, jadi sortedTo = -1
                steps[count++] = new Step(data, j, j + 1, swap, n - i, -1, text);
            }
        }
        steps[count++] = new Step(data, -1, -1, false, 0, -1, "Selesai! Semua data sudah terurut.");
        return steps;
    }
}
