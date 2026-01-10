package org.example.tracking;

import org.example.entities.DetectedObject;

import java.util.ArrayList;
import java.util.List;

public class MHTTracker {

    private final List<Track> tracks = new ArrayList<>();
    private static final int MAX_MISSING_FRAMES = 5;
    private static final double GATING_THRESHOLD = 50.0;

    private String lastDiagnostics = "Brak danych";
    private int nodesVisited = 0;

    public void updateTracks(List<DetectedObject> measurements) {
        for (Track t : tracks) {
            t.predict();
        }

        long startTime = System.nanoTime();
        int[] bestAssignment = solveBestAssociation(tracks, measurements);
        long duration = System.nanoTime() - startTime;

        boolean[] measurementUsed = new boolean[measurements.size()];
        int matchedCount = 0;
        int missedCount = 0;

        for (int trackIdx = 0; trackIdx < tracks.size(); trackIdx++) {
            int blobIdx = bestAssignment[trackIdx];

            if (blobIdx != -1) {
                tracks.get(trackIdx).update(measurements.get(blobIdx));
                measurementUsed[blobIdx] = true;
                matchedCount++;
            } else {
                missedCount++;
            }
        }

        int removedCount = 0;
        int sizeBefore = tracks.size();
        tracks.removeIf(t -> t.getMissingFrames() > MAX_MISSING_FRAMES);
        removedCount = sizeBefore - tracks.size();

        int newTracksCount = 0;
        for (int i = 0; i < measurements.size(); i++) {
            if (!measurementUsed[i]) {
                tracks.add(new Track(measurements.get(i)));
                newTracksCount++;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("--- DIAGNOSTYKA MHT ---\n");
        sb.append(String.format("Czas obl.: %.2f ms\n", duration / 1_000_000.0));
        sb.append("Węzły drzewa: ").append(nodesVisited).append("\n");
        sb.append("-----------------------\n");
        sb.append("Aktywne trasy: ").append(tracks.size()).append("\n");
        sb.append("Dopasowane (Match): ").append(matchedCount).append("\n");
        sb.append("Zgubione (Miss): ").append(missedCount).append("\n");
        sb.append("Nowe obiekty: ").append(newTracksCount).append("\n");
        sb.append("Usunięte (TimeOut): ").append(removedCount).append("\n");

        this.lastDiagnostics = sb.toString();
    }

    private int[] solveBestAssociation(List<Track> tracks, List<DetectedObject> blobs) {
        if (tracks.isEmpty()) return new int[0];

        nodesVisited = 0;

        int[] currentAssignment = new int[tracks.size()];
        boolean[] blobUsed = new boolean[blobs.size()];
        BestHypothesis best = new BestHypothesis(tracks.size());

        recursiveSearch(0, tracks, blobs, currentAssignment, blobUsed, 0.0, best);

        return best.assignment;
    }

    private void recursiveSearch(int trackIdx, List<Track> tracks, List<DetectedObject> blobs,
                                 int[] currentAssignment, boolean[] blobUsed,
                                 double currentLogLikelihood, BestHypothesis best) {

        nodesVisited++;

        if (trackIdx == tracks.size()) {
            if (currentLogLikelihood > best.maxLogLikelihood) {
                best.maxLogLikelihood = currentLogLikelihood;
                System.arraycopy(currentAssignment, 0, best.assignment, 0, currentAssignment.length);
            }
            return;
        }

        Track track = tracks.get(trackIdx);

        for (int i = 0; i < blobs.size(); i++) {
            if (!blobUsed[i]) {
                DetectedObject blob = blobs.get(i);
                if (distance(track, blob) > GATING_THRESHOLD) continue;

                double score = calculateGaussianScore(track, blob);
                blobUsed[i] = true;
                currentAssignment[trackIdx] = i;

                recursiveSearch(trackIdx + 1, tracks, blobs, currentAssignment, blobUsed,
                        currentLogLikelihood + score, best);

                blobUsed[i] = false;
            }
        }

        currentAssignment[trackIdx] = -1;
        double missPenalty = -10.0;
        recursiveSearch(trackIdx + 1, tracks, blobs, currentAssignment, blobUsed,
                currentLogLikelihood + missPenalty, best);
    }

    private double calculateGaussianScore(Track t, DetectedObject b) {
        double dx = b.getX() - t.getX();
        double dy = b.getY() - t.getY();
        double normX = (dx * dx) / (2 * t.getStdDevX() * t.getStdDevX());
        double normY = (dy * dy) / (2 * t.getStdDevY() * t.getStdDevY());
        return -(normX + normY);
    }

    private double distance(Track t, DetectedObject b) {
        return Math.sqrt(Math.pow(t.getX() - b.getX(), 2) + Math.pow(t.getY() - b.getY(), 2));
    }

    private static class BestHypothesis {
        double maxLogLikelihood = Double.NEGATIVE_INFINITY;
        final int[] assignment;

        BestHypothesis(int size) {
            this.assignment = new int[size];
        }
    }

    public List<Track> getTracks() {
        return tracks;
    }

    public String getLastDiagnostics() {
        return lastDiagnostics;
    }
}