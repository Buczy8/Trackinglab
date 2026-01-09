package org.example.ui;

import org.example.entities.DetectedObject;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;

public class RadarView extends JPanel {
    private final BufferedImage image;
    private final int width;
    private final int height;
    private final Random random = new Random();

    public RadarView(int width, int height) {
        this.width = width;
        this.height = height;
        // ZMIANA 1: Używamy TYPE_INT_RGB, żeby móc wyświetlać kolory!
        this.image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    }

    // Ta metoda zostaje do wyświetlania surowych danych i binaryzacji (na biało-czarno)
    public void renderData(double[][] rawData) {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int val = (int) Math.round(rawData[x][y]);
                if (val > 255) val = 255;
                if (val < 0) val = 0;

                // R=G=B -> Odcień szarości
                int color = (val << 16) | (val << 8) | val;
                image.setRGB(x, y, color);
            }
        }
        repaint();
    }

    // ZMIANA 2: Nowa metoda do rysowania kolorowych blobów
    public void renderBlobs(List<DetectedObject> blobs) {
        // 1. Czyścimy tło na czarno
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, width, height);
        g2d.dispose();

        // 2. Rysujemy każdy blob w innym kolorze
        for (DetectedObject blob : blobs) {
            // Losujemy jaskrawy kolor dla każdego obiektu
            int r = 100 + random.nextInt(155); // Jasne kolory (unikanie ciemnych)
            int g = 100 + random.nextInt(155);
            int b = 100 + random.nextInt(155);
            int color = (r << 16) | (g << 8) | b;

            // Malujemy każdy piksel należący do tego bloba
            for (Point p : blob.getPoints()) {
                // Sprawdzamy granice dla bezpieczeństwa
                if (p.x >= 0 && p.x < width && p.y >= 0 && p.y < height) {
                    image.setRGB(p.x, p.y, color);
                }
            }
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(image, 0, 0, this);
    }
}