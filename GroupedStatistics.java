
import java.util.*;
import java.util.regex.*;

public class GroupedStatistics {

    // Inner Class untuk Struktur Data
    static class KelasData {
        double batasBawah;
        double batasAtas;
        int frekuensi;
        double titikTengah; // xi
        double fXi; // f * xi
        double tepiBawah; // Tb

        public KelasData(double bb, double ba) {
            this.batasBawah = bb;
            this.batasAtas = ba;
            this.titikTengah = (bb + ba) / 2.0;
            // Asumsi data integer/continue standar: Tb = BB - 0.5
            this.tepiBawah = bb - 0.5;
        }

        public void setFrekuensi(int f) {
            this.frekuensi = f;
            this.fXi = f * this.titikTengah;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<KelasData> dataList = new ArrayList<>();

        System.out.println("=== Kalkulator Statistika Data Berkelompok Lengkap ===");

        // --- TAHAP 1: INPUT INTERVAL ---
        System.out.println("\n[Tahap 1] Masukkan Interval Kelas");
        System.out.println("Format: 'BatasBawah-BatasAtas' (contoh: 10-19 atau 10 19)");
        System.out.println("Ketik '---' (tiga strip) jika sudah selesai input interval.");

        while (true) {
            System.out.print("Input Interval: ");
            String input = scanner.nextLine().trim();
            if (input.equals("---")) {
                if (dataList.isEmpty()) {
                    System.out.println("Data kosong! Masukkan minimal satu interval.");
                    continue;
                }
                break;
            }

            Pattern pattern = Pattern.compile("(\\d+)(?:\\s+|\\s*-\\s*)(\\d+)");
            Matcher matcher = pattern.matcher(input);

            if (matcher.find()) {
                double bb = Double.parseDouble(matcher.group(1));
                double ba = Double.parseDouble(matcher.group(2));

                if (bb > ba) {
                    System.out.println("Error: Batas bawah harus lebih kecil atau sama dengan batas atas.");
                    continue;
                }

                dataList.add(new KelasData(bb, ba));
            } else {
                System.out.println("Format salah! Gunakan format '10-19' atau '10 19'.");
            }
        }

        // --- TAHAP 2: INPUT FREKUENSI ---
        System.out.println("\n[Tahap 2] Masukkan Frekuensi");
        int totalFreq = 0;
        for (KelasData kelas : dataList) {
            while (true) {
                System.out.printf("Frekuensi untuk interval [%.0f - %.0f]: ", kelas.batasBawah, kelas.batasAtas);
                try {
                    String fStr = scanner.nextLine();
                    int f = Integer.parseInt(fStr);
                    if (f < 0) {
                        System.out.println("Frekuensi tidak boleh negatif.");
                        continue;
                    }
                    kelas.setFrekuensi(f);
                    totalFreq += f;
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Input harus angka bulat!");
                }
            }
        }

        double p = dataList.get(0).batasAtas - dataList.get(0).batasBawah + 1;

        // --- OUTPUT TABEL ---
        System.out.println("\n=== Tabel Distribusi Frekuensi ===");
        System.out.printf("| %-15s | %-5s | %-8s | %-10s |%n", "Interval", "f", "xi", "f.xi");
        System.out.println("-----------------------------------------------------");
        double totalFXi = 0;
        for (KelasData k : dataList) {
            System.out.printf("| %-3.0f - %-4.0f       | %-5d | %-8.2f | %-10.2f |%n",
                    k.batasBawah, k.batasAtas, k.frekuensi, k.titikTengah, k.fXi);
            totalFXi += k.fXi;
        }
        System.out.println("-----------------------------------------------------");
        System.out.printf("| %-15s | %-5d | %-8s | %-10.2f |%n", "Total (Sigma)", totalFreq, "", totalFXi);

        // --- KALKULASI & SHOW YOUR WORK ---

        // 1. Mean
        System.out.println("\n=================================");
        System.out.println("[Langkah 1] Menghitung Rata-rata (Mean)");
        System.out.println("Rumus: Mean = Σ(f . xi) / Σf");
        double mean = totalFXi / totalFreq;
        System.out.printf("Mean = %.2f / %d%n", totalFXi, totalFreq);
        System.out.printf("Mean = %.4f%n", mean);

        // 2. Modus
        System.out.println("\n=================================");
        System.out.println("[Langkah 2] Menghitung Modus");
        int maxFreq = -1;
        List<KelasData> modes = new ArrayList<>();

        for (KelasData k : dataList) {
            if (k.frekuensi > maxFreq) {
                maxFreq = k.frekuensi;
                modes.clear();
                modes.add(k);
            } else if (k.frekuensi == maxFreq) {
                modes.add(k);
            }
        }

        if (modes.size() > 1) {
            System.out.println("Data Multimodal. Menghitung modus pertama.");
        }

        KelasData kelasMod = modes.get(0);
        int idxModus = dataList.indexOf(kelasMod);
        int freqPrev = (idxModus > 0) ? dataList.get(idxModus - 1).frekuensi : 0;
        int freqNext = (idxModus < dataList.size() - 1) ? dataList.get(idxModus + 1).frekuensi : 0;

        double d1 = kelasMod.frekuensi - freqPrev;
        double d2 = kelasMod.frekuensi - freqNext;

        System.out.printf("Kelas Modus: %.0f-%.0f (freq=%d)%n", kelasMod.batasBawah, kelasMod.batasAtas,
                kelasMod.frekuensi);
        System.out.printf("d1 = %d - %d = %.0f%n", kelasMod.frekuensi, freqPrev, d1);
        System.out.printf("d2 = %d - %d = %.0f%n", kelasMod.frekuensi, freqNext, d2);

        double modus = kelasMod.tepiBawah + (d1 / (d1 + d2)) * p;
        System.out.printf("Mo = %.2f + (%.0f / (%.0f + %.0f)) * %.0f%n", kelasMod.tepiBawah, d1, d1, d2, p);
        System.out.printf("Modus = %.4f%n", modus);

        // 3. Standar Deviasi
        System.out.println("\n=================================");
        System.out.println("[Langkah 3] Menghitung Standar Deviasi");

        double sumChiSquare = 0;
        System.out.printf("| %-8s | %-12s | %-12s | %-12s |%n", "xi", "xi - Mean", "(diff)^2", "f . (diff)^2");

        for (KelasData k : dataList) {
            double diff = k.titikTengah - mean;
            double sqDiff = diff * diff;
            double fSqDiff = k.frekuensi * sqDiff;
            sumChiSquare += fSqDiff;

            System.out.printf("| %-8.2f | %-12.2f | %-12.2f | %-12.2f |%n",
                    k.titikTengah, diff, sqDiff, fSqDiff);
        }
        System.out.println("Total Σ f(xi-x̄)^2 = " + String.format("%.4f", sumChiSquare));

        // SD Sampel (untuk KV)
        double stdDevSample = 0;
        if (totalFreq > 1) {
            double varSamp = sumChiSquare / (totalFreq - 1);
            stdDevSample = Math.sqrt(varSamp);
            System.out.printf("SD Sampel (s) = Akar(%.4f / %d) = %.4f%n", sumChiSquare, (totalFreq - 1), stdDevSample);
        } else {
            System.out.println("SD Sampel tidak terdefinisi (n=1).");
        }

        // SD Populasi (Opsional ditampilkan juga)
        double sdPop = Math.sqrt(sumChiSquare / totalFreq);
        System.out.printf("SD Populasi (σ) = Akar(%.4f / %d) = %.4f%n", sumChiSquare, totalFreq, sdPop);

        // 4. Kuartil (Q1, Q2/Median, Q3)
        System.out.println("\n=================================");
        System.out.println("[Langkah 4] Menghitung Kuartil (Q1, Q2, Q3)");
        calculatePartitionValue(1, 4, totalFreq, dataList, p, "Q1");
        calculatePartitionValue(2, 4, totalFreq, dataList, p, "Q2 (Median)");
        calculatePartitionValue(3, 4, totalFreq, dataList, p, "Q3");

        // 5. Desil 6 (D6)
        System.out.println("\n=================================");
        System.out.println("[Langkah 5] Menghitung Desil 6 (D6)");
        calculatePartitionValue(6, 10, totalFreq, dataList, p, "D6");

        // 6. Koefisien Variasi
        System.out.println("\n=================================");
        System.out.println("[Langkah 6] Menghitung Koefisien Variasi (KV)");
        if (totalFreq > 1) {
            double kv = (stdDevSample / mean) * 100;
            System.out.println("Rumus: KV = (SD Sampel / Mean) * 100%");
            System.out.printf("KV = (%.4f / %.4f) * 100%% = %.4f%%%n", stdDevSample, mean, kv);
        } else {
            System.out.println("KV tidak dapat dihitung.");
        }

        scanner.close();
    }

    // Helper: Menghitung Nilai Letak (Kuartil/Desil/Persentil)
    // Formula Umum: Tb + p * ((Letak - Fk) / fi)
    private static void calculatePartitionValue(int i, int parts, int n, List<KelasData> data, double p, String name) {
        System.out.println("\n--- Mencari " + name + " ---");
        double loc = (double) i * n / parts;
        System.out.printf("Letak %s = %d * %d / %d = %.1f (Data ke-%.1f)%n", name, i, n, parts, loc, loc);

        // Cari kelas
        int cumFreq = 0;
        int fk = 0;
        KelasData targetClass = null;

        for (KelasData k : data) {
            if (cumFreq + k.frekuensi >= loc) {
                targetClass = k;
                fk = cumFreq;
                break;
            }
            cumFreq += k.frekuensi;
        }

        if (targetClass != null) {
            System.out.printf("Kelas %s ada di interval %.0f-%.0f%n", name, targetClass.batasBawah,
                    targetClass.batasAtas);
            System.out.printf("Diketahui: Tb = %.1f, p = %.0f, Fk = %d, f = %d%n",
                    targetClass.tepiBawah, p, fk, targetClass.frekuensi);

            double frac = (loc - fk) / targetClass.frekuensi;
            double val = targetClass.tepiBawah + p * frac;

            System.out.printf("%s = %.2f + %.0f * ((%.1f - %d) / %d)%n",
                    name, targetClass.tepiBawah, p, loc, fk, targetClass.frekuensi);
            System.out.printf("%s = %.2f + %.0f * (%.4f)%n", name, targetClass.tepiBawah, p, frac);
            System.out.printf("%s = %.4f%n", name, val);
        } else {
            System.out.println("Tidak dapat menemukan kelas (Out of bounds).");
        }
    }
}
