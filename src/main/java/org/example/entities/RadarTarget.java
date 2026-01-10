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
        position.move(vx, vy);

        position.bounceFromBounds(boundsWidth, boundsHeight, vx, vy, new Position2D.VelocityReflector() {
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