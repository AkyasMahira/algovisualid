AlgoVisual ID - Visualisasi Algoritma (Swing)

Compile & jalankan:
  cd src
  javac *.java
  java Main

Modul (tab):
  Sorting      - Bubble, Selection, Insertion Sort
  Searching    - Linear dan Binary Search
  Stack/Queue  - push/pop dan enqueue/dequeue (array manual)
  Bandingkan   - dua algoritma sorting berdampingan
  Kuis         - 5 soal tebak langkah berikutnya

File utama:
  Main.java            - jendela, menu, tab
  Tema.java            - warna aplikasi di satu tempat
  *Panel.java          - GUI tiap modul (hanya memutar ulang langkah)
  BarPanel/SearchCanvas/StackQueueCanvas.java - penggambar tiap modul
  BubbleSort/SelectionSort/InsertionSort/LinearSearch/BinarySearch.java
                       - algoritma, mencatat tiap langkah ke array
  Step.java, SearchStep.java - data satu langkah
  Helper.java          - parsing input, perbandingan, teks penjelasan
  Kuis.java, Soal.java - pembuat soal dan datanya
