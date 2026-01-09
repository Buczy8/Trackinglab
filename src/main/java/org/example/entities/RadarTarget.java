package org.example.entities;

import org.example.position.Position2D;

import java.util.Random;

public class RadarTarget {
    private final Position2D position;
    private double vx, vy;
    private final double amplitude; // Jasność
    private final double sigma;     // Rozmiar (rozrzut Gaussa)

    // Parametry statyczne dla generatora losowego
    private static final Random random = new Random();

    public RadarTarget(int maxWidth, int maxHeight) {
        // Losowa pozycja startowa
        this.position = new Position2D(random.nextInt(maxWidth), random.nextInt(maxHeight));

        // Losowa prędkość
        this.vx = (random.nextDouble() - 0.5) * 4.0;
        this.vy = (random.nextDouble() - 0.5) * 4.0;

        // Losowe parametry echa
        this.amplitude = 300.0 + random.nextDouble() * 200.0; // Jasne (150-255)
        this.sigma = 2.0 + random.nextDouble() * 3.0;     // Rozmiar 2-5
    }

    public void updatePhysics(int boundsWidth, int boundsHeight) {
        position.move(vx, vy);

        // Logika odbicia wykorzystująca callback do zmiany prędkości
        position.bounceFromBounds(boundsWidth, boundsHeight, vx, vy, new Position2D.VelocityReflector() {
            @Override public void reverseX() { vx = -vx; }
            @Override public void reverseY() { vy = -vy; }
        });
    }

    // Gettery (tylko do odczytu dla generatora sygnału)
    public double getX() { return position.getX(); }
    public double getY() { return position.getY(); }
    public double getAmplitude() { return amplitude; }
    public double getSigma() { return sigma; }
}