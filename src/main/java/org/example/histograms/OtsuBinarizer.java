package org.example.histograms;

public class OtsuBinarizer {

    // Teraz wystarczy mniejszy mnożnik, bo Otsu dostanie "czyste" dane
    private static final double THRESHOLD_MULTIPLIER = 2.1;

    public double[][] binarize(double[][] rawData, int width, int height) {

        // 1. Znajdź wartość maksymalną w całych danych (może być np. 450.0)
        double maxVal = 0;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (rawData[x][y] > maxVal) maxVal = rawData[x][y];
            }
        }

        // Zabezpieczenie przed dzieleniem przez zero
        if (maxVal == 0) maxVal = 1;

        // 2. Zbuduj znormalizowany histogram (skalujemy wszystko do 0-255)
        int[] histogram = new int[256];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                // Skalowanie: (wartość / max) * 255
                int normalizedVal = (int) ((rawData[x][y] / maxVal) * 255);
                if (normalizedVal > 255) normalizedVal = 255; // Safety check
                histogram[normalizedVal]++;
            }
        }

        // 3. Oblicz próg Otsu na znormalizowanych danych (zwróci 0-255)
        int otsuNormThreshold = calculateOtsuThreshold(histogram, width * height);

        // 4. Przelicz próg z powrotem na rzeczywiste wartości
        // Jeśli próg wyszedł 200 (na skali 0-255), a maxVal to 500, to realny próg = (200/255)*500
        double realThreshold = (otsuNormThreshold / 255.0) * maxVal;

        // Dodatkowy mnożnik (jeśli potrzebny, np. 1.2 żeby wyciąć resztki)
        realThreshold *= THRESHOLD_MULTIPLIER;

        System.out.println("Max Value found: " + maxVal);
        System.out.println("Otsu Normalized: " + otsuNormThreshold);
        System.out.println("Real Threshold: " + realThreshold);

        // 5. binaryzacja
        double[][] binaryData = new double[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                binaryData[x][y] = (rawData[x][y] > realThreshold) ? 255.0 : 0.0;
            }
        }

        return binaryData;
    }

    // Ta metoda zostaje bez zmian (standardowa matematyka)
    private int calculateOtsuThreshold(int[] histogram, int totalPixels) {
        float sum = 0;
        for (int i = 0; i < 256; i++) sum += i * histogram[i];

        float sumB = 0;
        int wB = 0;
        int wF = 0;
        float varMax = 0;
        int threshold = 0;

        for (int t = 0; t < 256; t++) {
            wB += histogram[t];
            if (wB == 0) continue;
            wF = totalPixels - wB;
            if (wF == 0) break;
            sumB += (float) (t * histogram[t]);
            float mB = sumB / wB;
            float mF = (sum - sumB) / wF;
            float varBetween = (float) wB * (float) wF * (mB - mF) * (mB - mF);
            if (varBetween > varMax) {
                varMax = varBetween;
                threshold = t;
            }
        }
        return threshold;
    }
}
