package org.example.entities;

import java.awt.Point;
import java.util.ArrayList; // Dodano
import java.util.List;

public class DetectedObject {
    private final int id;
    private final double x;
    private final double y;
    private final double stdDevX;
    private final double stdDevY;
    private final int pixelCount;
    private final List<Point> points;

    private static int ID_COUNTER = 1;

    public DetectedObject(List<Point> pixels) {
        this.id = ID_COUNTER++;
        this.pixelCount = pixels.size();
        this.points = new ArrayList<>(pixels);

        // Obliczanie średniej (środka ciężkości)
        double sumX = 0;
        double sumY = 0;
        for (Point p : pixels) {
            sumX += p.x;
            sumY += p.y;
        }
        this.x = sumX / pixelCount;
        this.y = sumY / pixelCount;

        // Obliczanie odchylenia standardowego
        double sumSqDiffX = 0;
        double sumSqDiffY = 0;
        for (Point p : pixels) {
            sumSqDiffX += Math.pow(p.x - x, 2);
            sumSqDiffY += Math.pow(p.y - y, 2);
        }

        this.stdDevX = (pixelCount > 0) ? Math.sqrt(sumSqDiffX / pixelCount) : 0;
        this.stdDevY = (pixelCount > 0) ? Math.sqrt(sumSqDiffY / pixelCount) : 0;
    }

    public int getId() { return id; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getStdDevX() { return stdDevX; }
    public double getStdDevY() { return stdDevY; }
    public List<Point> getPoints() { return points; }

    @Override
    public String toString() {
        return String.format("Blob #%d [x=%.1f, y=%.1f, size=%d]", id, x, y, pixelCount);
    }
}