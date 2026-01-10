package org.example.image;

import org.example.entities.DetectedObject;

import java.awt.Point;
import java.util.*;

public class BlobDetector {

    private static final int MIN_PIXEL_COUNT = 15;

    public List<DetectedObject> extractBlobs(double[][] binaryData, int width, int height) {
        int[][] labels = new int[width][height];

        UnionFind equivalenceTable = new UnionFind(width * height / 2);

        int currentLabel = 1;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                if (binaryData[x][y] == 0) {
                    continue;
                }

                List<Integer> neighbors = getVisitedNeighbors(x, y, labels, width, height);

                if (neighbors.isEmpty()) {
                    labels[x][y] = currentLabel;
                    currentLabel++;
                } else {
                    int minLabel = Integer.MAX_VALUE;
                    for (int label : neighbors) {
                        if (label < minLabel) minLabel = label;
                    }

                    labels[x][y] = minLabel;

                    for (int label : neighbors) {
                        if (label != minLabel) {
                            equivalenceTable.union(minLabel, label);
                        }
                    }
                }
            }
        }

        Map<Integer, List<Point>> blobMap = new HashMap<>();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int l = labels[x][y];
                if (l > 0) {
                    int finalLabel = equivalenceTable.find(l);
                    labels[x][y] = finalLabel;

                    blobMap.computeIfAbsent(finalLabel, k -> new ArrayList<>()).add(new Point(x, y));
                }
            }
        }

        List<DetectedObject> detectedBlobs = new ArrayList<>();

        for (List<Point> points : blobMap.values()) {
            if (points.size() >= MIN_PIXEL_COUNT) {
                detectedBlobs.add(new DetectedObject(points));
            }
        }

        return detectedBlobs;
    }

    private List<Integer> getVisitedNeighbors(int x, int y, int[][] labels, int w, int h) {
        List<Integer> neighbors = new ArrayList<>();


        int[][] deltas = {
                {-1, -1},
                {0, -1},
                {1, -1},
                {-1, 0}
        };

        for (int[] d : deltas) {
            int nx = x + d[0];
            int ny = y + d[1];

            if (nx >= 0 && nx < w && ny >= 0 && ny < h) {
                if (labels[nx][ny] > 0) {
                    neighbors.add(labels[nx][ny]);
                }
            }
        }
        return neighbors;
    }

    private static class UnionFind {
        private final int[] parent;

        public UnionFind(int size) {
            parent = new int[size + 1];
            for (int i = 0; i < parent.length; i++) {
                parent[i] = i;
            }
        }

        public int find(int i) {
            if (parent[i] == i) {
                return i;
            }
            parent[i] = find(parent[i]);
            return parent[i];
        }

        public void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                if (rootI < rootJ) {
                    parent[rootJ] = rootI;
                } else {
                    parent[rootI] = rootJ;
                }
            }
        }
    }
}