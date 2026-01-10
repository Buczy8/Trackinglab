package org.example.tracking;

import org.example.entities.DetectedObject;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Klasa reprezentująca pojedynczy śledzony obiekt (ścieżkę).
 * Wykorzystuje Filtr Alfa-Beta do wygładzania ruchu i predykcji.
 */
public class Track {
    private final String id;
    private double x, y;          // Aktualna pozycja
    private double vx, vy;        // Wektor prędkości
    private int missingFrames;    // Licznik zgubionych klatek
    private final List<Point> history;

    // --- PARAMETRY FILTRU ALFA-BETA ---
    // ALPHA (0.85): Wysokie zaufanie do pomiaru pozycji.
    // Pozwala na szybką korektę, gdy obiekt skręca.
    private static final double ALPHA = 0.85;

    // BETA (0.05): Niskie zaufanie do nagłych zmian prędkości.
    // Nadaje obiektowi bezwładność - ignoruje szum (drgania bloba),
    // dzięki czemu predykcja jest stabilna.
    private static final double BETA = 0.05;

    // Parametry niepewności (Gauss)
    private double lastStdDevX = 5.0;
    private double lastStdDevY = 5.0;

    // Punkty ostatniego bloba (dla spójności wizualnej w RadarView)
    private List<Point> lastBlobPoints;
    private final int color;

    public Track(DetectedObject initialBlob) {
        this.id = UUID.randomUUID().toString().substring(0, 5);
        this.x = initialBlob.getX();
        this.y = initialBlob.getY();
        this.vx = 0;
        this.vy = 0;
        this.missingFrames = 0;
        this.history = new ArrayList<>();
        addHistoryPoint();

        this.lastStdDevX = Math.max(1.0, initialBlob.getStdDevX());
        this.lastStdDevY = Math.max(1.0, initialBlob.getStdDevY());
        this.lastBlobPoints = new ArrayList<>(initialBlob.getPoints());
        this.color = generateColorFromId(this.id.hashCode());
    }

    /**
     * KROK A: PREDYKCJA (Predict)
     * Przesuwa obiekt zgodnie z aktualnym wektorem prędkości.
     * Model ruchu: x_k+1 = x_k + v_k * dt
     */
    public void predict() {
        x += vx;
        y += vy;
        missingFrames++;
        addHistoryPoint();
    }

    /**
     * KROK B: KOREKTA (Update) - ZASTOSOWANIE FILTRU ALFA-BETA
     * Aktualizuje stan obiektu na podstawie pomiaru, redukując szum.
     */
    public void update(DetectedObject blob) {
        // 1. Obliczamy Residuum (Błąd predykcji)
        // Różnica między tym gdzie jestem (predykcja), a tym gdzie jest blob (pomiar).
        double residualX = blob.getX() - this.x;
        double residualY = blob.getY() - this.y;

        // 2. Korekta Pozycji (Filtr Alfa)
        // Przesuwamy się w stronę pomiaru, ale nie skaczemy tam w 100%.
        this.x = this.x + (ALPHA * residualX);
        this.y = this.y + (ALPHA * residualY);

        // 3. Korekta Prędkości (Filtr Beta)
        // Zmieniamy prędkość powoli, ucząc się na błędach predykcji.
        // To eliminuje "drganie" wektora przy szumie pomiarowym.
        this.vx = this.vx + (BETA * residualX);
        this.vy = this.vy + (BETA * residualY);

        // 4. Aktualizacja parametrów statystycznych
        this.lastStdDevX = Math.max(1.0, blob.getStdDevX());
        this.lastStdDevY = Math.max(1.0, blob.getStdDevY());
        this.lastBlobPoints = new ArrayList<>(blob.getPoints());

        this.missingFrames = 0; // Obiekt odnaleziony
    }

    private void addHistoryPoint() {
        history.add(new Point((int)x, (int)y));
        if (history.size() > 50) history.remove(0);
    }

    private int generateColorFromId(int id) {
        int hash = id * 987654321;
        int r = (hash & 0xFF) % 156 + 100;
        int g = ((hash >> 8) & 0xFF) % 156 + 100;
        int b = ((hash >> 16) & 0xFF) % 156 + 100;
        return (r << 16) | (g << 8) | b;
    }

    // Gettery
    public double getX() { return x; }
    public double getY() { return y; }
    public double getVx() { return vx; }
    public double getVy() { return vy; }
    public double getStdDevX() { return lastStdDevX; }
    public double getStdDevY() { return lastStdDevY; }
    public String getId() { return id; }
    public int getMissingFrames() { return missingFrames; }
    public List<Point> getHistory() { return history; }
    public int getColor() { return color; }
    public List<Point> getLastBlobPoints() { return lastBlobPoints; }
}