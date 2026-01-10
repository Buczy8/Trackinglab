package org.example.tracking;

import org.example.entities.DetectedObject;
import org.example.utils.ColorUtils;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Track {
    private final String id;
    private double x, y;
    private double vx, vy;
    private int missingFrames;
    private final List<Point> history;
    private int updatesCount = 0;

    private static final double ALPHA = 0.85;
    private static final double BETA = 0.05;

    private double lastStdDevX = 5.0;
    private double lastStdDevY = 5.0;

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
        this.color = ColorUtils.generateColorFromId(this.id.hashCode());
    }

    public void predict() {
        x += vx;
        y += vy;
        missingFrames++;
        addHistoryPoint();
    }

    public void update(DetectedObject blob) {
        double residualX = blob.getX() - this.x;
        double residualY = blob.getY() - this.y;

        if (updatesCount == 0) {
            this.vx = residualX;
            this.vy = residualY;

            this.x = blob.getX();
            this.y = blob.getY();
        } else {
            this.x = this.x + (ALPHA * residualX);
            this.y = this.y + (ALPHA * residualY);

            this.vx = this.vx + (BETA * residualX);
            this.vy = this.vy + (BETA * residualY);
        }

        this.lastStdDevX = Math.max(1.0, blob.getStdDevX());
        this.lastStdDevY = Math.max(1.0, blob.getStdDevY());
        this.lastBlobPoints = new ArrayList<>(blob.getPoints());

        this.missingFrames = 0;
        this.updatesCount++;
    }

    private void addHistoryPoint() {
        history.add(new Point((int) x, (int) y));
        if (history.size() > 50) history.removeFirst();
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getVx() {
        return vx;
    }

    public double getVy() {
        return vy;
    }

    public double getStdDevX() {
        return lastStdDevX;
    }

    public double getStdDevY() {
        return lastStdDevY;
    }

    public String getId() {
        return id;
    }

    public int getMissingFrames() {
        return missingFrames;
    }

    public List<Point> getHistory() {
        return history;
    }

    public int getColor() {
        return color;
    }

    public List<Point> getLastBlobPoints() {
        return lastBlobPoints;
    }
}