import java.util.Random;

public class PenjumlahanParalel {
    public static void main(String[] args) throws InterruptedException {

        // Tentukan berapa banyak angka yang mau dijumlahkan
        int ukuran = 10_000_000; // 10 juta angka

        // Siapkan tempat untuk menyimpan angka-angka tersebut
        int[] angka = new int[ukuran];

        // Isi setiap slot dengan angka acak antara 0 sampai 99
        Random acak = new Random();
        for (int i = 0; i < ukuran; i++) {
            angka[i] = acak.nextInt(100);
        }

        // Cek berapa banyak "jalur kerja" (inti CPU) di komputer
        // Ibarat kasir: makin banyak kasir, makin cepat selesai
        int jumlahThread = Runtime.getRuntime().availableProcessors();
        System.out.println("Jumlah inti CPU (jalur kerja): " + jumlahThread);

        // Bagi data menjadi beberapa potongan
        int potongan = ukuran / jumlahThread;

        // Tempat menyimpan hasil dari tiap thread
        long[] hasilBagian = new long[jumlahThread];

        // Membuat thread
        Thread[] threads = new Thread[jumlahThread];

        // Catat waktu mulai
        long mulai = System.nanoTime();

        // Jalankan thread secara bersamaan
        for (int i = 0; i < jumlahThread; i++) {

            // Tentukan bagian data untuk thread ini
            int awal = i * potongan;
            int akhir = (i == jumlahThread - 1) ? ukuran : awal + potongan;
            int bagian = i; // simpan indeks

            // Buat thread (pekerja)
            threads[i] = new Thread(() -> {
                long jumlah = 0;

                // Hitung bagian data masing-masing
                for (int j = awal; j < akhir; j++) {
                    jumlah += angka[j];
                }

                // Simpan hasilnya
                hasilBagian[bagian] = jumlah;
            });

            // Jalankan thread (bekerja bersamaan)
            threads[i].start();
        }

        // Tunggu semua thread selesai
        for (int i = 0; i < jumlahThread; i++) {
            threads[i].join();
        }

        // Gabungkan semua hasil
        long total = 0;
        for (int i = 0; i < jumlahThread; i++) {
            total += hasilBagian[i];
        }

        // Catat waktu selesai
        long selesai = System.nanoTime();

        // Hitung durasi (dalam milidetik)
        double durasi = (selesai - mulai) / 1_000_000.0;

        // Tampilkan hasil
        System.out.println("=== PENJUMLAHAN PARALEL ===");
        System.out.println("Jumlah data   : " + ukuran);
        System.out.println("Jumlah thread : " + jumlahThread);
        System.out.println("Total         : " + total);
        System.out.printf("Waktu eksekusi: %.3f ms%n", durasi);

        // Kesimpulan:
        // Paralel = data dibagi & dikerjakan bersamaan → lebih cepat
    }
}