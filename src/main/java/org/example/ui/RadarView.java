package org.example.ui;

import org.example.entities.DetectedObject;
import org.example.tracking.Track;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

import org.example.utils.ColorUtils;

public class RadarView extends JPanel {
    private final BufferedImage image;
    private final int width;
    private final int height;

    private static final int VELOCITY_VECTOR_SCALE = 7;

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
            int baseColor = ColorUtils.generateColorFromId(blob.getId());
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

            List<Point> lastBlobPoints = t.getLastBlobPoints();
            if (lastBlobPoints != null) {
                int rgb = t.getColor();
                for (Point p : lastBlobPoints) {
                    if (p.x >= 0 && p.x < width && p.y >= 0 && p.y < height) {
                        image.setRGB(p.x, p.y, rgb);
                    }
                }
            }

            g2d.setColor(trackColor);
            List<Point> history = t.getHistory();
            if (history.size() > 1) {
                int[] xPoints = new int[history.size()];
                int[] yPoints = new int[history.size()];
                for (int i = 0; i < history.size(); i++) {
                    xPoints[i] = history.get(i).x;
                    yPoints[i] = history.get(i).y;
                }
                float thickness = (float) Math.max(t.getStdDevX(), t.getStdDevY()) * 4.0f;
                if (thickness < 3.0f) thickness = 3.0f;

                g2d.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                g2d.drawPolyline(xPoints, yPoints, history.size());
            }

            int startX = (int) t.getX();
            int startY = (int) t.getY();
            int endX = startX + (int)(t.getVx() * VELOCITY_VECTOR_SCALE);
            int endY = startY + (int)(t.getVy() * VELOCITY_VECTOR_SCALE);

            int gatingRadius = 10;
            g2d.setStroke(new BasicStroke(1));

            g2d.setColor(Color.BLUE);
            g2d.drawOval(endX - gatingRadius, endY - gatingRadius, gatingRadius * 2, gatingRadius * 2);

        }
        g2d.dispose();
        repaint();
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(image, 0, 0, this);
    }
}