package org.example.ui;

import org.example.image.BlobDetector;
import org.example.entities.DetectedObject;
import org.example.entities.RadarTarget;
import org.example.histograms.OtsuBinarizer;
import org.example.signal.SignalGenerator;
import org.example.tracking.MHTTracker;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainForm extends JFrame {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int TARGET_COUNT = 3;

    private final RadarView radarView;
    private final List<RadarTarget> targets;
    private final SignalGenerator signalGenerator;
    private final OtsuBinarizer otsuBinarizer;
    private final BlobDetector blobDetector;
    private final MHTTracker tracker;

    private double[][] currentRawData;

    private double[][] currentBinaryData;
    private List<DetectedObject> currentBlobs;

    private JTextArea statusArea;

    public MainForm() {
        setTitle("Tracking Lab - Full Pipeline Diagnostics");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        this.signalGenerator = new SignalGenerator();
        this.radarView = new RadarView(WIDTH, HEIGHT);
        this.targets = new ArrayList<>();
        this.otsuBinarizer = new OtsuBinarizer();
        this.blobDetector = new BlobDetector();
        this.tracker = new MHTTracker();

        resetSimulation();
        initializeComponents();

        setSize(1100, 650);
        setLocationRelativeTo(null);
    }

    private void initializeComponents() {
        JPanel sidePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        sidePanel.setPreferredSize(new Dimension(190, HEIGHT));

        JPanel buttonContainer = new JPanel(new GridLayout(6, 1, 5, 5));

        JButton btnGenerate = new JButton("Generuj dane");
        JButton btnThreshold = new JButton("Proguj dane");
        JButton btnBlobs = new JButton("Ekstrakcja blobów");
        JButton btnAssociate = new JButton("Asocjacja danych");

        JButton btnTest = new JButton("Test (Full Cycle)");
        btnTest.setBackground(new Color(220, 255, 220));

        statusArea = new JTextArea("SYSTEM GOTOWY\n\nWymagana kolejność:\n1. Generuj\n2. Proguj\n3. Ekstrakcja\n4. Asocjacja");
        statusArea.setEditable(false);
        statusArea.setLineWrap(true);
        statusArea.setWrapStyleWord(true);
        statusArea.setFont(new Font("Monospaced", Font.PLAIN, 10));
        statusArea.setBackground(new Color(230, 230, 230));

        JScrollPane scrollPane = new JScrollPane(statusArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setPreferredSize(new Dimension(180, 280));
        scrollPane.setBorder(BorderFactory.createEtchedBorder());

        btnGenerate.addActionListener(_ -> performGenerationStep());
        btnThreshold.addActionListener(_ -> performThresholdingStep());
        btnBlobs.addActionListener(_ -> performBlobExtractionStep());
        btnAssociate.addActionListener(_ -> performAssociationStep());
        btnTest.addActionListener(_ -> performFullCycleStep());

        getRootPane().setDefaultButton(btnTest);

        buttonContainer.add(btnGenerate);
        buttonContainer.add(btnThreshold);
        buttonContainer.add(btnBlobs);
        buttonContainer.add(btnAssociate);
        buttonContainer.add(btnTest);

        sidePanel.add(buttonContainer);
        sidePanel.add(Box.createVerticalStrut(10));
        sidePanel.add(scrollPane);

        add(sidePanel, BorderLayout.WEST);
        add(radarView, BorderLayout.CENTER);
    }

    private void resetSimulation() {
        targets.clear();
        for (int i = 0; i < TARGET_COUNT; i++) {
            targets.add(new RadarTarget(WIDTH, HEIGHT));
        }
    }

    private void performGenerationStep() {
        for (RadarTarget t : targets) {
            t.updatePhysics(WIDTH, HEIGHT);
        }
        currentRawData = signalGenerator.generateRawData(WIDTH, HEIGHT, targets);

        currentBinaryData = null;
        currentBlobs = null;

        radarView.renderData(currentRawData);

        statusArea.setText("--- KROK 1: GENEROWANIE ---\n" +
                "Cele: " + targets.size() + "\n" +
                "Szum: Gaussowski\n\n" +
                "-> Teraz kliknij 'Proguj dane'.");
        statusArea.setCaretPosition(0);
    }

    private void performThresholdingStep() {
        if (currentRawData == null) {
            JOptionPane.showMessageDialog(this, "Najpierw wygeneruj dane (Krok 1)!");
            return;
        }

        currentBinaryData = otsuBinarizer.binarize(currentRawData, WIDTH, HEIGHT);

        currentBlobs = null;

        radarView.renderData(currentBinaryData);

        statusArea.setText("""
                --- KROK 2: OTSU ---
                Obraz binarny gotowy i zapisany w pamięci.
                Próg dobrany automatycznie.
                
                -> Teraz kliknij 'Ekstrakcja blobów'.""");
        statusArea.setCaretPosition(0);
    }

    private void performBlobExtractionStep() {
        if (currentBinaryData == null) {
            JOptionPane.showMessageDialog(this, "Brak obrazu binarnego! Kliknij najpierw 'Proguj dane' (Krok 2).");
            return;
        }

        currentBlobs = blobDetector.extractBlobs(currentBinaryData, WIDTH, HEIGHT);

        statusArea.setText("--- KROK 3: EKSTRAKCJA ---\n" +
                "Wykryto obiektów: " + currentBlobs.size() + "\n" +
                "Użyto zapisanego obrazu binarnego.\n\n" +
                "-> Teraz kliknij 'Asocjacja danych'.");

        radarView.renderBlobs(currentBlobs);
        statusArea.setCaretPosition(0);
    }

    private void performAssociationStep() {
        if (currentBlobs == null) {
            JOptionPane.showMessageDialog(this, "Brak blobów! Kliknij najpierw 'Ekstrakcja blobów' (Krok 3).");
            return;
        }

        tracker.updateTracks(currentBlobs);

        statusArea.setText(tracker.getLastDiagnostics());
        if (currentRawData != null) {
            radarView.renderData(currentRawData);
        }
        //radarView.renderBlobs(currentBlobs);
        radarView.renderTracks(tracker.getTracks());
        statusArea.setCaretPosition(0);
    }

    private void performFullCycleStep() {
        for (RadarTarget t : targets) {
            t.updatePhysics(WIDTH, HEIGHT);
        }
        currentRawData = signalGenerator.generateRawData(WIDTH, HEIGHT, targets);

        currentBinaryData = otsuBinarizer.binarize(currentRawData, WIDTH, HEIGHT);

        currentBlobs = blobDetector.extractBlobs(currentBinaryData, WIDTH, HEIGHT);

        tracker.updateTracks(currentBlobs);

        String report = "=== PEŁNY CYKL ===\n\n" +
                "[1] Sygnał: OK\n" +
                "[2] Binaryzacja: OK\n" +
                "[3] Ekstrakcja: " + currentBlobs.size() + " blobów\n" +
                tracker.getLastDiagnostics();

        statusArea.setText(report);
        statusArea.setCaretPosition(0);
        radarView.renderData(currentRawData);
        //radarView.renderBlobs(currentBlobs);
        radarView.renderTracks(tracker.getTracks());
    }
}