package org.example.image;

import org.example.entities.DetectedObject;

import java.awt.Point;
import java.util.*;

public class BlobDetector {

    // Ustawienie sita na szum (zgodnie z wcześniejszymi ustaleniami)
    private static final int MIN_PIXEL_COUNT = 15;

    public List<DetectedObject> extractBlobs(double[][] binaryData, int width, int height) {
        // Tablica na etykiety (labels) - rozmiar taki sam jak obraz
        int[][] labels = new int[width][height];

        // Struktura do rozwiązywania konfliktów (Union-Find)
        // Musi być wystarczająco duża, by pomieścić maksymalną możliwą liczbę etykiet
        UnionFind equivalenceTable = new UnionFind(width * height / 2);

        int currentLabel = 1;

        // --- KROK 1: PIERWSZE PRZEJŚCIE (First Pass) ---
        // Przeglądamy piksele wiersz po wierszu (y), potem kolumna po kolumnie (x)
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                // Jeśli to tło (czarny piksel), pomijamy
                if (binaryData[x][y] == 0) {
                    continue;
                }

                // Sprawdzamy sąsiadów, których JUŻ ODWIEDZILIŚMY (8-sąsiedztwo)
                // W skanowaniu rastrowym (od góry do dołu, od lewej do prawej) są to:
                // Górny-Lewy, Górny, Górny-Prawy, Lewy
                List<Integer> neighbors = getVisitedNeighbors(x, y, labels, width, height);

                if (neighbors.isEmpty()) {
                    // Brak sąsiadów z etykietą -> Nowy obiekt -> Nowa etykieta
                    labels[x][y] = currentLabel;
                    currentLabel++;
                } else {
                    // Sąsiedzi mają etykiety. Znajdź najmniejszą (root)
                    int minLabel = Integer.MAX_VALUE;
                    for (int label : neighbors) {
                        if (label < minLabel) minLabel = label;
                    }

                    // Przypisz pikselowi najmniejszą etykietę sąsiada
                    labels[x][y] = minLabel;

                    // ZAPISZ KONFLIKTY (Equivalence Resolution)
                    // Jeśli sąsiedzi mają różne etykiety, połącz je w unię
                    for (int label : neighbors) {
                        if (label != minLabel) {
                            equivalenceTable.union(minLabel, label);
                        }
                    }
                }
            }
        }

        // --- KROK 2: DRUGIE PRZEJŚCIE (Second Pass) ---
        // Aktualizujemy etykiety do ich wersji ostatecznych ("korzeni")
        // Grupujemy punkty według ostatecznej etykiety
        Map<Integer, List<Point>> blobMap = new HashMap<>();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int l = labels[x][y];
                if (l > 0) {
                    // Znajdź "prawdziwą" etykietę (rozwiąż konflikt)
                    int finalLabel = equivalenceTable.find(l);
                    labels[x][y] = finalLabel; // Opcjonalnie: aktualizacja tablicy

                    // Dodaj punkt do mapy
                    blobMap.computeIfAbsent(finalLabel, k -> new ArrayList<>()).add(new Point(x, y));
                }
            }
        }

        // --- KROK 3: BUDOWANIE OBIEKTÓW I FILTRACJA ---
        List<DetectedObject> detectedBlobs = new ArrayList<>();

        for (List<Point> points : blobMap.values()) {
            // Tutaj działa "sito" na szum (np. > 15 pikseli)
            if (points.size() >= MIN_PIXEL_COUNT) {
                detectedBlobs.add(new DetectedObject(points));
            }
        }

        return detectedBlobs;
    }

    // Pomocnicza metoda do pobierania etykiet sąsiadów (tylko tych już odwiedzonych!)
    private List<Integer> getVisitedNeighbors(int x, int y, int[][] labels, int w, int h) {
        List<Integer> neighbors = new ArrayList<>();

        // Sprawdzamy 4 pozycje (maska filtra):
        // [1] [2] [3]
        // [4] [X]

        int[][] deltas = {
                {-1, -1}, // 1. Górny-Lewy
                { 0, -1}, // 2. Górny
                { 1, -1}, // 3. Górny-Prawy
                {-1,  0}  // 4. Lewy
        };

        for (int[] d : deltas) {
            int nx = x + d[0];
            int ny = y + d[1];

            // Czy w granicach i czy ma etykietę (>0)
            if (nx >= 0 && nx < w && ny >= 0 && ny < h) {
                if (labels[nx][ny] > 0) {
                    neighbors.add(labels[nx][ny]);
                }
            }
        }
        return neighbors;
    }

    // Klasa wewnętrzna realizująca strukturę Union-Find (zbiory rozłączne)
    // Służy do szybkiego rozwiązywania konfliktów etykiet
    private static class UnionFind {
        private final int[] parent;

        public UnionFind(int size) {
            parent = new int[size + 1];
            for (int i = 0; i < parent.length; i++) {
                parent[i] = i; // Na początku każdy jest swoim własnym rodzicem
            }
        }

        // Znajdź korzeń etykiety (z kompresją ścieżki)
        public int find(int i) {
            if (parent[i] == i) {
                return i;
            }
            parent[i] = find(parent[i]); // Kompresja ścieżki
            return parent[i];
        }

        // Połącz dwa zbiory (rozwiąż konflikt)
        public void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                // Podpinamy jeden pod drugiego (prosta unia)
                // Zawsze mniejszy numer wygrywa dla porządku
                if (rootI < rootJ) {
                    parent[rootJ] = rootI;
                } else {
                    parent[rootI] = rootJ;
                }
            }
        }
    }
}