package org.example.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class RadarView extends JPanel {
    private final BufferedImage image;
    private final int width;
    private final int height;

    public RadarView(int width, int height) {
        this.width = width;
        this.height = height;
        this.image = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
    }

    // Konwersja surowych danych (double) na piksele (int RGB)
    public void renderData(double[][] rawData) {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int val = (int) Math.round(rawData[x][y]);

                // Clamp (przycięcie do 0-255)
                if (val > 255) val = 255;
                if (val < 0) val = 0;

                // Skala szarości: R=G=B=val
                int color = (val << 16) | (val << 8) | val;
                image.setRGB(x, y, color);
            }
        }
        repaint(); // Wymuś odświeżenie panelu
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(image, 0, 0, this);
    }
}