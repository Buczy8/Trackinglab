package org.example.entities;

import org.example.position.Position2D;

import java.util.Random;

public class RadarTarget {
    private final Position2D position;
    private double vx, vy;
    private final double amplitude;
    private final double sigma;

    private static final Random random = new Random();

    public RadarTarget(int maxWidth, int maxHeight) {
        this.position = new Position2D(random.nextInt(maxWidth), random.nextInt(maxHeight));

        this.vx = (random.nextDouble() - 0.5) * 4.0;
        this.vy = (random.nextDouble() - 0.5) * 4.0;

        this.amplitude = 300.0 + random.nextDouble() * 200.0;
        this.sigma = 2.0 + random.nextDouble() * 3.0;
    }

    public void updatePhysics(int boundsWidth, int boundsHeight) {
        // --- NOWOŚĆ: Dodanie losowych manewrów ---
        // Zmieniamy lekko prędkość w losowym kierunku
        double maneuverFactor = 0.6; // Siła manewrowania (im większa, tym bardziej "nerwowe" ruchy)

        vx += (random.nextDouble() - 0.5) * maneuverFactor;
        vy += (random.nextDouble() - 0.5) * maneuverFactor;

        // Ograniczenie prędkości maksymalnej (żeby nie rozpędzały się w nieskończoność)
        double maxSpeed = 3.0;
        double speed = Math.sqrt(vx * vx + vy * vy);
        if (speed > maxSpeed) {
            vx = (vx / speed) * maxSpeed;
            vy = (vy / speed) * maxSpeed;
        }
        // -----------------------------------------

        position.move(vx, vy);

        position.bounceFromBounds(boundsWidth, boundsHeight, new Position2D.VelocityReflector() {
            @Override
            public void reverseX() {
                vx = -vx;
            }

            @Override
            public void reverseY() {
                vy = -vy;
            }
        });
    }

    public double getX() {
        return position.getX();
    }

    public double getY() {
        return position.getY();
    }

    public double getAmplitude() {
        return amplitude;
    }

    public double getSigma() {
        return sigma;
    }
}