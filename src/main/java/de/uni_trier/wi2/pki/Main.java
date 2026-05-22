package de.uni_trier.wi2.pki;

import de.uni_trier.wi2.pki.io.CSVReader;
import de.uni_trier.wi2.pki.io.XMLWriter;
import de.uni_trier.wi2.pki.postprocess.CrossValidator;
import de.uni_trier.wi2.pki.postprocess.ReducedErrorPruner;
import de.uni_trier.wi2.pki.preprocess.BinningDiscretizer;
import de.uni_trier.wi2.pki.preprocess.EqualFrequencyDiscretization;
import de.uni_trier.wi2.pki.preprocess.EqualWidthDiscretization;
import de.uni_trier.wi2.pki.preprocess.KMeansDiscretizer;
import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.util.ID3Utils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Main {
    private static final String FILE_NAME = "Austin_Animal_Center.csv";

    // In der neuen internen Tabelle ist das Label an Position 4.
    private static final int LABEL_ATTR_INDEX = 4;

    // Anzahl der Bins fuer numerische Attribute.
    private static final int NUMBER_OF_BINS = 4;

    // Fuer die Aufgabe wird 5-fold cross-validation benutzt.
    private static final int NUMBER_OF_FOLDS = 5;

    // Begrenzung der Baumtiefe, damit der Baum nicht zu gross wird.
    private static final int MAX_TREE_DEPTH = 4;
    private static final int BREED_COLUMN = 10;
    private static final int COLOR_COLUMN = 11;
    private static final int ANIMAL_TYPE_COLUMN = 7;
    private static final int AGE_COLUMN = 9;
    private static final int OUTCOME_TYPE_COLUMN = 5;
    // Moegliche Werte: "equal-width", "equal-frequency", "k-means"
    private static final String DISCRETIZATION_METHOD = "equal-width";

    public static void main(String[] args) {

        // CSV einlesen
        List<String[]> parsedLines;
        try {
            parsedLines = CSVReader.readCsvToArray("target/classes/" + FILE_NAME, ",", true);
        } catch (IOException e) {
            System.out.println("File kann nicht gelesen werden: " + e.getMessage());
            return;
        }

        // Falls keine Daten eingelesen wurden, wird das Programm beendet.
        if (parsedLines == null || parsedLines.isEmpty()) {
            System.out.println("Keine Daten gefunden.");
            return;
        }

        List<Object[]> dataset = new ArrayList<>();

        // CSV-Zeilen in Object[] umwandeln.
        for (String[] line : parsedLines) {
            // Wenn eine Zeile zu kurz ist, kann sie nicht benutzt werden.
            if (line.length < 12) {
                continue;
            }
        // Interne Reihenfolge der Attribute:
        // 0 = Breed als Mix, Pure oder Unbekannt
        // 1 = Color als Einfarbig, Zweifarbig oder Unbekannt
        // 2 = Animal Type
        // 3 = Age upon Outcome in Tagen
        // 4 = AdoptedYesNo -> Label
            Object[] row = new Object[5];

            row[0] = simplifyBreed(line[BREED_COLUMN]);
            row[1] = colorToClass(line[COLOR_COLUMN]);
            row[2] = clean(line[ANIMAL_TYPE_COLUMN]);

            String ageInDays = ageToDays(line[AGE_COLUMN]);
            if (ageInDays.isEmpty()) {
                continue;
            }
            row[3] = ageInDays;

            String outcomeType = clean(line[OUTCOME_TYPE_COLUMN]);
            if (outcomeType.isEmpty()) {
                continue;
            }
            row[4] = adoptedYesNo(outcomeType);

            dataset.add(row);
        }

        // Wenn nach der Filterung keine Daten vorhanden sind, abbrechen.
        if (dataset.isEmpty()) {
            System.out.println("Es gibt keine Datensaetze");
            return;
        }

        // Aufgabe 1b: numerische Attribute diskretisieren.
        // In unserer Tabelle ist nur das Alter numerisch.
        BinningDiscretizer discretizer = createDiscretizer();
        dataset = discretizer.discretize(NUMBER_OF_BINS, dataset, 3);

        // Aufgabe 2: Cross-Validation ohne Pruning.
        System.out.println("Cross-Validation ohne Pruning:");
        DecisionTree treeWithoutPruning = CrossValidator.performCrossValidation(
                dataset,
                LABEL_ATTR_INDEX,
                (data, label) -> ID3Utils.createTree(data, label, MAX_TREE_DEPTH),
                NUMBER_OF_FOLDS
        );

        // Aufgabe 3: Cross-Validation mit Reduced Error Pruning.
        System.out.println("Cross-Validation mit Pruning:");
        DecisionTree treeWithPruning = CrossValidator.performCrossValidation(
                dataset,
                LABEL_ATTR_INDEX,
                Main::createTreeWithPruning,
                NUMBER_OF_FOLDS
        );

        // Die beiden gelernten Entscheidungsbaeume als XML speichern.
        try {
            XMLWriter.writeXML("decision_tree.xml", treeWithoutPruning);
            XMLWriter.writeXML("decision_tree_pruned.xml", treeWithPruning);
            System.out.println("XML-Dateien wurden erstellt.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static DecisionTree createTreeWithPruning(List<Object[]> dataset, Integer labelAttributeIndex) {
        if (dataset == null || dataset.size() < 2) {
            return ID3Utils.createTree(dataset, labelAttributeIndex, MAX_TREE_DEPTH);
        }

        // Daten kopieren und mischen, damit die Pruning-Daten zufaellig sind.
        List<Object[]> shuffledDataset = new ArrayList<>(dataset);
        Collections.shuffle(shuffledDataset, new Random(42));

        // 20 Prozent der Trainingsdaten werden fuer das Pruning reserviert.
        int pruningSize = (int) Math.round(shuffledDataset.size() * 0.2);

        if (pruningSize < 1) {
            pruningSize = 1;
        }

        if (pruningSize >= shuffledDataset.size()) {
            pruningSize = shuffledDataset.size() - 1;
        }

        List<Object[]> trainingData = new ArrayList<>();
        List<Object[]> pruningData = new ArrayList<>();

        // Aufteilen in Trainingsdaten und Pruning-Daten.
        for (int i = 0; i < shuffledDataset.size(); i++) {
            if (i < pruningSize) {
                pruningData.add(shuffledDataset.get(i));
            } else {
                trainingData.add(shuffledDataset.get(i));
            }
        }

        // Baum nur mit den Trainingsdaten bauen.
        DecisionTree tree = ID3Utils.createTree(trainingData, labelAttributeIndex, MAX_TREE_DEPTH);

        // Danach wird mit den Pruning-Daten gepruned.
        ReducedErrorPruner pruner = new ReducedErrorPruner();
        pruner.prune(tree, pruningData, labelAttributeIndex);

        return tree;
    }

    private static String clean(String value) {
        if (value == null) {
            return "";
        }

        // Anfuehrungszeichen entfernen und Leerzeichen am Anfang/Ende loeschen.
        value = value.replace("\"", "").trim();

        if (value.equalsIgnoreCase("null")
                || value.equalsIgnoreCase("<null>")
                || value.equals("?")) {
            return "";
        }

        return value;
    }

    private static String simplifyBreed(String breed) {
        breed = clean(breed).toLowerCase();

        if (breed.isEmpty()){
            return "Unbekannt";
        }
        if (breed.contains("mix")) {
            return "Mix";
        }

        return "Pure";
    }

    private static String colorToClass(String colorValue) {
        colorValue = clean(colorValue);

        if (colorValue.isEmpty()) {
            return "Unbekannt";
        }

        String[] colors = colorValue.split("/");

        if (colors.length == 1) {
            return "Einfarbig";
        }

        return "Zweifarbig";
    }

    private static String ageToDays(String value) {
        value = clean(value).toLowerCase();

        if (value.isEmpty()) {
            return "";
        }

        String[] parts = value.split(" ");

        if (parts.length < 2) {
            return "";
        }

        int number;

        try {
            number = Integer.parseInt(parts[0]);
        } catch (NumberFormatException e) {
            return "";
        }

        String unit = parts[1];

        if (unit.startsWith("day")) {
            return String.valueOf(number);
        }

        if (unit.startsWith("week")) {
            return String.valueOf(number * 7);
        }

        if (unit.startsWith("month")) {
            return String.valueOf(number * 30);
        }

        if (unit.startsWith("year")) {
            return String.valueOf(number * 365);
        }

        return "0";
    }

    private static String adoptedYesNo(String outcomeType) {
        outcomeType = clean(outcomeType);

        if (outcomeType.equalsIgnoreCase("Adoption")) {
            return "True";
        }
        return "False";
    }
    private static BinningDiscretizer createDiscretizer() {
        if (DISCRETIZATION_METHOD.equals("equal-frequency")) {
            return new EqualFrequencyDiscretization();
        }

        if (DISCRETIZATION_METHOD.equals("k-means")) {
            return new KMeansDiscretizer();
        }

        return new EqualWidthDiscretization();
    }
}