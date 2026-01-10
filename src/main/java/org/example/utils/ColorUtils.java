package org.example.utils;

public class ColorUtils {

    public static int generateColorFromId(int id) {
        int hash = id * 987654321;
        int r = (hash & 0xFF) % 156 + 100;
        int g = ((hash >> 8) & 0xFF) % 156 + 100;
        int b = ((hash >> 16) & 0xFF) % 156 + 100;
        return (r << 16) | (g << 8) | b;
    }
}