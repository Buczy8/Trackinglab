package org.example.ui;

import org.example.entities.DetectedObject;
import org.example.tracking.Track;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Komponent widoku radaru.
 * Wizualizuje: Szum, Bloby, Trasy i Wektory Prędkości.
 */
public class RadarView extends JPanel {
    private final BufferedImage image;
    private final int width;
    private final int height;

    // Skala rysowania wektora prędkości (zielona kreska)
    private static final int VELOCITY_VECTOR_SCALE = 15; // Zwiększyłem, żeby był wyraźniejszy

    public RadarView(int width, int height) {
        this.width = width;
        this.height = height;
        this.image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    }

    public void renderData(double[][] rawData) {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int val = (int) Math.round(rawData[x][y]);
                if (val > 255) val = 255;
                if (val < 0) val = 0;
                int color = (val << 16) | (val << 8) | val;
                image.setRGB(x, y, color);
            }
        }
        repaint();
    }

    public void renderBlobs(List<DetectedObject> blobs) {
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, width, height);
        g2d.dispose();

        for (DetectedObject blob : blobs) {
            int baseColor = generateColorFromId(blob.getId());
            for (Point p : blob.getPoints()) {
                if (p.x >= 0 && p.x < width && p.y >= 0 && p.y < height) {
                    image.setRGB(p.x, p.y, baseColor);
                }
            }
        }
        repaint();
    }

    public void renderTracks(List<Track> tracks) {
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (Track t : tracks) {
            Color trackColor = new Color(t.getColor());

            // 1. Spójność wizualna: Malujemy bloba na kolor trasy
            List<Point> lastBlobPoints = t.getLastBlobPoints();
            if (lastBlobPoints != null) {
                int rgb = t.getColor();
                for (Point p : lastBlobPoints) {
                    if (p.x >= 0 && p.x < width && p.y >= 0 && p.y < height) {
                        image.setRGB(p.x, p.y, rgb);
                    }
                }
            }

            // 2. Historia ruchu (ogon)
            g2d.setColor(trackColor);
            List<Point> history = t.getHistory();
            if (history.size() > 1) {
                int[] xPoints = new int[history.size()];
                int[] yPoints = new int[history.size()];
                for (int i = 0; i < history.size(); i++) {
                    xPoints[i] = history.get(i).x;
                    yPoints[i] = history.get(i).y;
                }
                g2d.drawPolyline(xPoints, yPoints, history.size());
            }

            // 3. Wektor prędkości (Predykcja wizualna)
            int startX = (int) t.getX();
            int startY = (int) t.getY();
            int endX = startX + (int)(t.getVx() * VELOCITY_VECTOR_SCALE);
            int endY = startY + (int)(t.getVy() * VELOCITY_VECTOR_SCALE);

            g2d.setColor(Color.GREEN);
            // Linia przerywana dla wektora predykcji
            Stroke dashed = new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0);
            g2d.setStroke(dashed);
            g2d.drawLine(startX, startY, endX, endY);

            // Grot wektora
            g2d.setStroke(new BasicStroke(1));
            g2d.fillOval(endX - 3, endY - 3, 6, 6);

            // 4. ID
            g2d.setColor(Color.WHITE);
            g2d.drawString(t.getId(), startX + 10, startY - 10);
        }
        g2d.dispose();
        repaint();
    }

    private int generateColorFromId(int id) {
        int hash = id * 987654321;
        int r = (hash & 0xFF) % 156 + 100;
        int g = ((hash >> 8) & 0xFF) % 156 + 100;
        int b = ((hash >> 16) & 0xFF) % 156 + 100;
        return (r << 16) | (g << 8) | b;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(image, 0, 0, this);
    }
}