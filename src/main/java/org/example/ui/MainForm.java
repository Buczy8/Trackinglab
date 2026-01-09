package org.example.ui;

import org.example.entities.RadarTarget;
import org.example.signal.SignalGenerator;
import org.example.histograms.OtsuBinarizer;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainForm extends JFrame {
    // Stałe konfiguracyjne
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int TARGET_COUNT = 3;

    // Komponenty
    private final RadarView radarView;
    private final List<RadarTarget> targets;
    private final SignalGenerator signalGenerator;
    private final OtsuBinarizer otsuBinarizer;

    // Przechowujemy aktualne surowe dane, żeby móc je sprogować bez ponownego generowania
    private double[][] currentRawData;

    public MainForm() {
        setTitle("Tracking Lab");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Inicjalizacja logiki i danych
        this.signalGenerator = new SignalGenerator();
        this.radarView = new RadarView(WIDTH, HEIGHT);
        this.targets = new ArrayList<>();
        this.otsuBinarizer = new OtsuBinarizer();

        // Wstępna generacja celów
        resetSimulation();

        // Budowa interfejsu
        initializeComponents();

        // Ustawienia okna
        setSize(1000, 650);
        setLocationRelativeTo(null);
    }

    private void initializeComponents() {
        // Lewy panel z przyciskami
        JPanel sidePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        sidePanel.setPreferredSize(new Dimension(150, HEIGHT));

        JPanel buttonContainer = new JPanel(new GridLayout(5, 1, 5, 5));

        JButton btnGenerate = new JButton("Generuj dane");
        JButton btnThreshold = new JButton("Proguj dane");
        JButton btnBlobs = new JButton("Ekstrakcja blobów");
        JButton btnAssociate = new JButton("Asocjacja danych");

        // GENEROWANIE (Tworzy szum + obiekty)
        btnGenerate.addActionListener(e -> performGenerationStep());

        // PROGOWANIE (Otsu)
        btnThreshold.addActionListener(e -> performThresholdingStep());

        buttonContainer.add(btnGenerate);
        buttonContainer.add(btnThreshold);
        buttonContainer.add(btnBlobs);
        buttonContainer.add(btnAssociate);

        sidePanel.add(buttonContainer);

        // Dodanie do okna
        add(sidePanel, BorderLayout.WEST);
        add(radarView, BorderLayout.CENTER);
    }

    private void resetSimulation() {
        targets.clear();
        for (int i = 0; i < TARGET_COUNT; i++) {
            targets.add(new RadarTarget(WIDTH, HEIGHT));
        }
    }

    // Główna pętla symulacji
    private void performGenerationStep() {
        // 1. Zaktualizuj fizykę (ruch)
        for (RadarTarget t : targets) {
            t.updatePhysics(WIDTH, HEIGHT);
        }

        // 2. Wygeneruj dane sygnałowe
        currentRawData = signalGenerator.generateRawData(WIDTH, HEIGHT, targets);

        // 3. Wyświetl wynik
        radarView.renderData(currentRawData);
    }

    private void performThresholdingStep() {
        if (currentRawData == null) {
            JOptionPane.showMessageDialog(this, "Najpierw wygeneruj dane!");
            return;
        }

        // Użycie klasy OtsuBinarizer
        double[][] binaryData = otsuBinarizer.binarize(currentRawData, WIDTH, HEIGHT);

        // Wyświetlenie wyniku (Obraz czarno-biały)
        radarView.renderData(binaryData);
    }
}