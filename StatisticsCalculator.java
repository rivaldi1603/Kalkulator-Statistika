
import java.util.*;

public class StatisticsCalculator {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Program Statistik Data Numerik Lengkap ===");
        System.out.println("Masukkan sekumpulan angka (pisahkan dengan spasi atau koma):");

        if (!scanner.hasNextLine()) {
            System.out.println("Input tidak valid.");
            return;
        }
        String inputLine = scanner.nextLine();

        String[] tokens = inputLine.replace(",", " ").trim().split("\\s+");

        if (tokens.length == 0 || tokens[0].isEmpty()) {
            System.out.println("Tidak ada data yang dimasukkan.");
            return;
        }

        double[] data = new double[tokens.length];
        try {
            for (int i = 0; i < tokens.length; i++) {
                data[i] = Double.parseDouble(tokens[i]);
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Input harus berupa angka valid.");
            return;
        }

        int n = data.length;

        // 1. Data Mentah
        System.out.println("\n[Data Awal]");
        System.out.println("Data Mentah: " + Arrays.toString(data));

        // 2. Sorting
        Arrays.sort(data);
        System.out.println("Data Terurut (Ascending): " + Arrays.toString(data));
        System.out.println("Jumlah Data (n): " + n);

        // 3. Mean
        System.out.println("\n[Langkah 1] Menghitung Rata-rata (Mean):");
        double sum = 0;
        StringBuilder sumSteps = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sum += data[i];
            sumSteps.append(format(data[i]));
            if (i < n - 1)
                sumSteps.append(" + ");
        }
        double mean = sum / n;
        System.out.println("x̄ = (" + sumSteps + ") / " + n);
        System.out.printf("x̄ = %s / %d%n", format(sum), n);
        System.out.printf("x̄ = %.4f%n", mean);

        // 4. Std Dev
        System.out.println("\n[Langkah 2] Menghitung Selisih Kuadrat (x - mean)^2:");
        double sumSquaredDiff = 0;
        for (double x : data) {
            double diff = x - mean;
            double squaredDiff = diff * diff;
            sumSquaredDiff += squaredDiff;
            System.out.printf("+ (%s - %.4f)^2 = %.4f%n", format(x), mean, squaredDiff);
        }
        System.out.printf("Total Sigma (Σ) = %.4f%n", sumSquaredDiff);

        // 5. Hasil Akhir Std Dev
        System.out.println("\n[Langkah 3] Hasil Standar Deviasi:");
        double variancePop = sumSquaredDiff / n;
        double stdDevPop = Math.sqrt(variancePop);
        System.out.printf("SD Populasi (σ) = Akar(%.4f / %d) = %.4f%n", sumSquaredDiff, n, stdDevPop);

        double stdDevSample = 0;
        if (n > 1) {
            double varianceSample = sumSquaredDiff / (n - 1);
            stdDevSample = Math.sqrt(varianceSample);
            System.out.printf("SD Sampel (s)   = Akar(%.4f / %d) = %.4f%n", sumSquaredDiff, (n - 1), stdDevSample);
        } else {
            System.out.println("SD Sampel (s)   = Tidak terdefinisi (n=1)");
        }

        // 6. Median (Q2)
        System.out.println("\n[Langkah 4] Menghitung Median (Nilai Tengah):");
        double median;
        if (n % 2 != 0) {
            int index = (n + 1) / 2;
            median = data[index - 1]; // 0-indexed
            System.out.printf("Karena n=%d (ganjil), Median adalah data ke-%d%n", n, index);
            System.out.printf("Median = %s%n", format(median));
        } else {
            int idx1 = n / 2;
            int idx2 = idx1 + 1;
            double val1 = data[idx1 - 1];
            double val2 = data[idx2 - 1];
            median = (val1 + val2) / 2;
            System.out.printf("Karena n=%d (genap), Median adalah rata-rata data ke-%d dan ke-%d%n", n, idx1, idx2);
            System.out.printf("Median = (%s + %s) / 2 = %.4f%n", format(val1), format(val2), median);
        }

        // 7. Modus
        System.out.println("\n[Langkah 5] Menghitung Modus:");
        Map<Double, Integer> freqMap = new LinkedHashMap<>(); // LinkedHashMap agar urutan insert terjaga (sorted)
        for (double x : data) {
            freqMap.put(x, freqMap.getOrDefault(x, 0) + 1);
        }

        int maxFreq = 0;
        for (int freq : freqMap.values()) {
            if (freq > maxFreq)
                maxFreq = freq;
        }

        if (maxFreq == 1) {
            System.out.println("Tidak ada modus (semua data muncul 1 kali).");
        } else {
            System.out.print("Modus (muncul " + maxFreq + " kali): ");
            boolean first = true;
            for (Map.Entry<Double, Integer> entry : freqMap.entrySet()) {
                if (entry.getValue() == maxFreq) {
                    if (!first)
                        System.out.print(", ");
                    System.out.print(format(entry.getKey()));
                    first = false;
                }
            }
            System.out.println();
        }

        // 8. Kuartil (Interpolasi Linear)
        System.out.println("\n[Langkah 6] Menghitung Kuartil (Interpolasi Linear i(n+1)/4):");
        calculateAndPrintInterpolation("Q1", 1, n, data, 4);
        calculateAndPrintInterpolation("Q2 (Median Interpolasi)", 2, n, data, 4);
        calculateAndPrintInterpolation("Q3", 3, n, data, 4);

        // 9. Desil 6
        System.out.println("\n[Langkah 7] Menghitung Desil 6 (Interpolasi Linear i(n+1)/10):");
        calculateAndPrintInterpolation("D6", 6, n, data, 10);

        // 10. Koefisien Variasi
        System.out.println("\n[Langkah 8] Menghitung Koefisien Variasi (KV):");
        if (n > 1) {
            double kv = (stdDevSample / mean) * 100;
            System.out.println("Rumus: KV = (SD Sampel / Rata-rata) * 100%");
            System.out.printf("KV = (%.4f / %.4f) * 100%% = %.4f%%%n", stdDevSample, mean, kv);
        } else {
            System.out.println("KV tidak dapat dihitung (SD Sampel tidak terdefinisi).");
        }

        scanner.close();
    }

    // Helper untuk interpolasi
    private static void calculateAndPrintInterpolation(String name, int i, int n, double[] data, int div) {
        double loc = (double) i * (n + 1) / div;
        int idx = (int) loc; // Bagian integer dari posisi
        double dec = loc - idx; // Bagian desimal

        // Safety check
        if (idx < 1) { // n=0 case usually caught earlier, but n small?
            // e.g D1 for n=1: 1*2/10 = 0.2 -> idx 0. Out of bound logic usually
            // If idx=0 and loc>0, we interpolate between imaginary 0 and 1??
            // Standard formula assumes i(n+1) >= 1 usually or handle low n specially.
            // For simplicity, let's clamp or show message
            System.out.printf("Letak %s = %.2f (Data terlalu sedikit)%n", name, loc);
            return;
        }

        System.out.printf("Letak %s = %d*(%d+1)/%d = %.2f%n", name, i, n, div, loc);

        double result;
        if (dec == 0) {
            // Tepat di data ke-idx
            if (idx > n) {
                // Should imply i=4(Q4) etc.
                System.out.printf("Index %d out of bounds%n", idx);
                return;
            }
            result = data[idx - 1];
            System.out.printf("%s = Data ke-%d = %s%n", name, idx, format(result));
        } else {
            // Interpolasi
            // Data ke-idx (val1) dan Data ke-(idx+1) (val2)
            if (idx >= n) {
                // loc > n, cant interpolate up
                result = data[n - 1];
                System.out.printf("%s = Data ke-%d (Maksimum) = %s%n", name, n, format(result));
            } else {
                double val1 = data[idx - 1];
                double val2 = data[idx];
                result = val1 + dec * (val2 - val1);

                System.out.printf("   = Data_%d + %.2f * (Data_%d - Data_%d)%n", idx, dec, (idx + 1), idx);
                System.out.printf("   = %s + %.2f * (%s - %s)%n", format(val1), dec, format(val2), format(val1));
                System.out.printf("   = %.4f%n", result);
            }
        }
    }

    private static String format(double val) {
        if (val % 1 == 0) {
            return String.format("%.0f", val);
        }
        return String.valueOf(val);
    }
}
