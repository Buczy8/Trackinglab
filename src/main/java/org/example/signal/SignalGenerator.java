package org.example.signal;

import org.example.entities.RadarTarget;

import java.util.List;
import java.util.Random;

public class SignalGenerator {
    private final Random random = new Random();

    // Metoda zwraca surową macierz danych
    public double[][] generateRawData(int width, int height, List<RadarTarget> targets) {
        double[][] data = new double[width][height];

        // Generowanie Szumu Tła
        fillWithNoise(data, width, height);

        // Nakładanie Sygnałów Obiektów
        for (RadarTarget target : targets) {
            addGaussianEcho(data, width, height, target);
        }

        return data;
    }

    private void fillWithNoise(double[][] data, int w, int h) {
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                // Szum tła (0-255)
                data[x][y] = random.nextInt(255);
            }
        }
    }

    private void addGaussianEcho(double[][] data, int w, int h, RadarTarget t) {
        // rysujemy tylko w kwadracie 3*sigma wokół środka
        int range = (int) Math.ceil(t.getSigma() * 3);

        int startX = Math.max(0, (int) t.getX() - range);
        int endX = Math.min(w - 1, (int) t.getX() + range);
        int startY = Math.max(0, (int) t.getY() - range);
        int endY = Math.min(h - 1, (int) t.getY() + range);

        for (int x = startX; x <= endX; x++) {
            for (int y = startY; y <= endY; y++) {
                double distSq = Math.pow(x - t.getX(), 2) + Math.pow(y - t.getY(), 2);

                // Wzór Gaussa: A * exp(-d^2 / 2*sigma^2)
                double value = t.getAmplitude() * Math.exp(-distSq / (2 * Math.pow(t.getSigma(), 2)));

                // Addytywność sygnału (szum + echo)
                data[x][y] += value;
            }
        }
    }
}