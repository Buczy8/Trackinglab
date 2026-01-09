package org.example.position;

public class Position2D {
    private double x;
    private double y;

    public Position2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void move(double vx, double vy) {
        this.x += vx;
        this.y += vy;
    }

    // Prosta walidacja granic (odbijanie od ścian)
    public void bounceFromBounds(int width, int height, double vx, double vy, VelocityReflector reflector) {
        if (x < 0 || x > width) reflector.reverseX();
        if (y < 0 || y > height) reflector.reverseY();
    }

    public double getX() { return x; }
    public double getY() { return y; }

    // Interfejs funkcjonalny do odwracania prędkości w obiekcie nadrzędnym
    public interface VelocityReflector {
        void reverseX();
        void reverseY();
    }
}