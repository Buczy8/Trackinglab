package org.example.ui;

import org.example.image.BlobDetector; // Upewnij się, że masz ten import
import org.example.entities.DetectedObject;
import org.example.entities.RadarTarget;
import org.example.histograms.OtsuBinarizer;
import org.example.signal.SignalGenerator;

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
    private final BlobDetector blobDetector; // NOWE POLE

    private double[][] currentRawData;

    public MainForm() {
        setTitle("Tracking Lab - Blobs");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        this.signalGenerator = new SignalGenerator();
        this.radarView = new RadarView(WIDTH, HEIGHT);
        this.targets = new ArrayList<>();
        this.otsuBinarizer = new OtsuBinarizer();
        this.blobDetector = new BlobDetector(); // INICJALIZACJA

        resetSimulation();
        initializeComponents();

        setSize(1000, 650);
        setLocationRelativeTo(null);
    }

    private void initializeComponents() {
        JPanel sidePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        sidePanel.setPreferredSize(new Dimension(150, HEIGHT));

        JPanel buttonContainer = new JPanel(new GridLayout(5, 1, 5, 5));

        JButton btnGenerate = new JButton("Generuj dane");
        JButton btnThreshold = new JButton("Proguj dane");
        JButton btnBlobs = new JButton("Ekstrakcja blobów"); // Ten przycisk teraz zadziała
        JButton btnAssociate = new JButton("Asocjacja danych");

        btnGenerate.addActionListener(e -> performGenerationStep());
        btnThreshold.addActionListener(e -> performThresholdingStep());

        // PODPIĘCIE AKCJI
        btnBlobs.addActionListener(e -> performBlobExtractionStep());

        buttonContainer.add(btnGenerate);
        buttonContainer.add(btnThreshold);
        buttonContainer.add(btnBlobs);
        buttonContainer.add(btnAssociate);

        sidePanel.add(buttonContainer);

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
        radarView.renderData(currentRawData);
    }

    private void performThresholdingStep() {
        if (currentRawData == null) {
            JOptionPane.showMessageDialog(this, "Najpierw wygeneruj dane!");
            return;
        }
        double[][] binaryData = otsuBinarizer.binarize(currentRawData, WIDTH, HEIGHT);
        radarView.renderData(binaryData);
    }

    // NOWA METODA - Logika przycisku "Ekstrakcja blobów"
    private void performBlobExtractionStep() {
        if (currentRawData == null) {
            JOptionPane.showMessageDialog(this, "Brak danych! Wygeneruj je najpierw.");
            return;
        }

        // 1. Musimy najpierw zrobić binaryzację (nawet jeśli użytkownik nie kliknął "Proguj")
        double[][] binaryData = otsuBinarizer.binarize(currentRawData, WIDTH, HEIGHT);

        // 2. Wykrywamy obiekty (Bloby)
        List<DetectedObject> blobs = blobDetector.extractBlobs(binaryData, WIDTH, HEIGHT);

        // 3. Wypisujemy info w konsoli (dla pewności)
        System.out.println("Znaleziono obiektów: " + blobs.size());
        for (DetectedObject obj : blobs) {
            System.out.println(obj);
        }

        // 4. Wizualizujemy kolorowe bloby
        radarView.renderBlobs(blobs);
    }
}