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
    private static final int TARGET_COUNT = 10;

    private final RadarView radarView;
    private final List<RadarTarget> targets;
    private final SignalGenerator signalGenerator;
    private final OtsuBinarizer otsuBinarizer;
    private final BlobDetector blobDetector;
    private final MHTTracker tracker;

    private double[][] currentRawData;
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

        setSize(1000, 650);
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

        // --- KONFIGURACJA POLA STATUSU ---
        statusArea = new JTextArea("SYSTEM GOTOWY\n\nKliknij 'Test', aby uruchomić pełny cykl.");
        statusArea.setEditable(false);
        statusArea.setLineWrap(true);
        statusArea.setWrapStyleWord(true);
        statusArea.setFont(new Font("Monospaced", Font.PLAIN, 10));
        statusArea.setBackground(new Color(230, 230, 230));
        // Usuwamy ramkę z samego pola tekstowego, bo scrollPane będzie miał swoją
        // statusArea.setBorder(BorderFactory.createEtchedBorder());

        // --- DODANIE SCROLLA (Paska przewijania) ---
        JScrollPane scrollPane = new JScrollPane(statusArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER); // Bo mamy lineWrap
        scrollPane.setPreferredSize(new Dimension(180, 280)); // Rozmiar ustawiamy na ScrollPane, a nie TextArea
        scrollPane.setBorder(BorderFactory.createEtchedBorder()); // Ramka na scrollu wygląda lepiej

        // Podpięcie akcji
        btnGenerate.addActionListener(e -> performGenerationStep());
        btnThreshold.addActionListener(e -> performThresholdingStep());
        btnBlobs.addActionListener(e -> performBlobExtractionStep());
        btnAssociate.addActionListener(e -> performAssociationStep());
        btnTest.addActionListener(e -> performFullCycleStep());

        getRootPane().setDefaultButton(btnTest);

        buttonContainer.add(btnGenerate);
        buttonContainer.add(btnThreshold);
        buttonContainer.add(btnBlobs);
        buttonContainer.add(btnAssociate);
        buttonContainer.add(btnTest);

        sidePanel.add(buttonContainer);
        sidePanel.add(Box.createVerticalStrut(10));

        // ZMIANA: Dodajemy scrollPane, a nie samo statusArea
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

    // --- METODY KROKOWE ---

    private void performGenerationStep() {
        for (RadarTarget t : targets) {
            t.updatePhysics(WIDTH, HEIGHT);
        }
        currentRawData = signalGenerator.generateRawData(WIDTH, HEIGHT, targets);
        radarView.renderData(currentRawData);

        statusArea.setText("--- GENEROWANIE ---\n" +
                "Fizyka zaktualizowana.\n" +
                "Cele w symulacji: " + targets.size() + "\n" +
                "Dodano szum Gaussowski.\n" +
                "Wygenerowano obraz: " + WIDTH + "x" + HEIGHT);
        // Automatyczne przewinięcie na górę
        statusArea.setCaretPosition(0);
    }

    private void performThresholdingStep() {
        if (currentRawData == null) {
            JOptionPane.showMessageDialog(this, "Najpierw wygeneruj dane!");
            return;
        }
        double[][] binaryData = otsuBinarizer.binarize(currentRawData, WIDTH, HEIGHT);
        radarView.renderData(binaryData);

        statusArea.setText("--- OTSU BINARYZACJA ---\n" +
                "Analiza histogramu...\n" +
                "Próg (Threshold): AUTO\n" +
                "Modyfikator: x2.0 (Szum)\n" +
                "Status: Obraz binarny gotowy.");
        statusArea.setCaretPosition(0);
    }

    private void performBlobExtractionStep() {
        if (currentRawData == null) {
            JOptionPane.showMessageDialog(this, "Brak danych!");
            return;
        }
        double[][] binaryData = otsuBinarizer.binarize(currentRawData, WIDTH, HEIGHT);
        List<DetectedObject> blobs = blobDetector.extractBlobs(binaryData, WIDTH, HEIGHT);

        statusArea.setText("--- EKSTRAKCJA BLOBÓW ---\n" +
                "Algorytm: CCL (8-sąsiedztwo)\n" +
                "Filtr szumu: >15 pikseli\n" +
                "--------------------------\n" +
                "WYKRYTO OBIEKTÓW: " + blobs.size() + "\n" +
                "--------------------------\n" +
                "(To są surowe detekcje,\njeszcze nie powiązane)");
        radarView.renderBlobs(blobs);
        statusArea.setCaretPosition(0);
    }

    private void performAssociationStep() {
        if (currentRawData == null) {
            JOptionPane.showMessageDialog(this, "Brak danych!");
            return;
        }
        double[][] binaryData = otsuBinarizer.binarize(currentRawData, WIDTH, HEIGHT);
        List<DetectedObject> blobs = blobDetector.extractBlobs(binaryData, WIDTH, HEIGHT);
        tracker.updateTracks(blobs);

        statusArea.setText(tracker.getLastDiagnostics());
        radarView.renderBlobs(blobs);
        radarView.renderTracks(tracker.getTracks());
        statusArea.setCaretPosition(0);
    }

    // --- PEŁNY CYKL (TEST) ---
    private void performFullCycleStep() {
        // 1. Fizyka
        for (RadarTarget t : targets) {
            t.updatePhysics(WIDTH, HEIGHT);
        }
        currentRawData = signalGenerator.generateRawData(WIDTH, HEIGHT, targets);

        // 2. Otsu + Bloby
        double[][] binaryData = otsuBinarizer.binarize(currentRawData, WIDTH, HEIGHT);
        List<DetectedObject> blobs = blobDetector.extractBlobs(binaryData, WIDTH, HEIGHT);

        // 3. Tracker
        tracker.updateTracks(blobs);

        // 4. BUDOWANIE RAPORTU ZBIORCZEGO
        StringBuilder report = new StringBuilder();

        report.append("=== RAPORT CYKLU ===\n\n");
        report.append("[1] SYGNAŁ\n");
        report.append("Cele symulowane: ").append(targets.size()).append("\n");
        report.append("Obraz: ").append(WIDTH).append("x").append(HEIGHT).append("\n\n");

        report.append("[2] PRZETWARZANIE\n");
        report.append("Metoda Otsu: OK\n");
        report.append("Bloby (CCL): ").append(blobs.size()).append(" detekcji\n\n");

        report.append(tracker.getLastDiagnostics());

        statusArea.setText(report.toString());
        // To jest ważne: przewija scrolla na samą górę, żebyś widział początek raportu
        statusArea.setCaretPosition(0);

        // 5. Wizualizacja
        radarView.renderBlobs(blobs);
        radarView.renderTracks(tracker.getTracks());
    }
}