package de.uni_trier.wi2.pki;

import de.uni_trier.wi2.pki.io.CSVReader;
import de.uni_trier.wi2.pki.io.XMLWriter;
import de.uni_trier.wi2.pki.postprocess.CrossValidator;
import de.uni_trier.wi2.pki.postprocess.ReducedErrorPruner;
import de.uni_trier.wi2.pki.preprocess.BinningDiscretizer;
import de.uni_trier.wi2.pki.preprocess.EqualWidthDiscretization;
import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.util.ID3Utils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Main {
    private static final String FILE_NAME = "Austin_Animal_Center_test.csv";

    // In der neuen internen Tabelle ist das Label an Position 4.
    private static final int LABEL_ATTR_INDEX = 4;

    // Anzahl der Bins fuer numerische Attribute.
    private static final int NUMBER_OF_BINS = 4;

    // Fuer die Aufgabe wird 5-fold cross-validation benutzt.
    private static final int NUMBER_OF_FOLDS = 5;

    // Begrenzung der Baumtiefe, damit der Baum nicht zu gross wird.
    private static final int MAX_TREE_DEPTH = 4;

    public static void main(String[] args) {

        final String DELIMITER = ",";

        // CSV einlesen
        List<String[]> parsedLines;
        try {
            parsedLines = CSVReader.readCsvToArray("target/classes/" + FILE_NAME, DELIMITER, true);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        // Falls keine Daten eingelesen wurden, wird das Programm beendet.
        if (parsedLines == null || parsedLines.isEmpty()) {
            System.out.println("Keine Daten gefunden.");
            return;
        }

        // Wir benutzen diese Spalten aus der originalen CSV:
        // 10 = Breed
        // 11 = Color
        // 7  = Animal Type
        // 9  = Age upon Outcome
        // 5  = Outcome Type -> Label
        //
        // Animal ID, Name, DateTime und Geschlecht werden nicht benutzt.
        int[] usedColumns = {10, 11, 7, 9, 5};

        // Neue interne Reihenfolge:
        // 0 = Breed als Mix oder Pure
        // 1 = Color als Einfarbig/Zweifarbig/Mehrfarbig
        // 2 = Animal Type
        // 3 = Age upon Outcome
        // 4 = Outcome Type -> Label
        List<Object[]> dataset = new ArrayList<>();

        // CSV-Zeilen in Object[] umwandeln.
        for (String[] line : parsedLines) {
            // Wenn eine Zeile zu kurz ist, kann sie nicht benutzt werden.
            if (line.length < 12) {
                continue;
            }

            Object[] row = new Object[usedColumns.length];

            // Nur die ausgewaehlten Spalten werden uebernommen.
            for (int i = 0; i < usedColumns.length; i++) {
                row[i] = clean(line[usedColumns[i]]);
            }

            // Breed steht intern an Position 0.
            // Aus vielen Rassen wird nur Mix oder Pure gemacht.
            row[0] = simplifyBreed(String.valueOf(row[0]));

            // Color steht intern an Position 1.
            // Aus vielen Farben wird Einfarbig, Zweifarbig oder Mehrfarbig gemacht.
            row[1] = colorToClass(String.valueOf(row[1]));

            // Age upon Outcome steht intern an Position 3.
            // Werte wie "2 years", "3 months" oder "1 week" werden in Tage umgerechnet.
            row[3] = ageToDays(String.valueOf(row[3]));

            // Zeilen ohne Label werden nicht benutzt.
            if (!String.valueOf(row[LABEL_ATTR_INDEX]).isEmpty()) {
                dataset.add(row);
            }
        }

        // Wenn nach der Filterung keine Daten vorhanden sind, abbrechen.
        if (dataset.isEmpty()) {
            System.out.println("Es gibt keine Datensaetze mit gueltigem Label.");
            return;
        }

        System.out.println("Verwendete Datensaetze: " + dataset.size());

        // Automatisch erkennen, welche Attribute numerisch sind.
        ArrayList<Boolean> attrIsContinuous = findContinuousAttributes(dataset, LABEL_ATTR_INDEX);

        // Aufgabe 1b: numerische Attribute diskretisieren.
        // Hier wird EqualWidthDiscretization verwendet.
        BinningDiscretizer discretizer = new EqualWidthDiscretization();

        for (int i = 0; i < attrIsContinuous.size(); i++) {
            // Das Label wird nicht diskretisiert.
            if (i != LABEL_ATTR_INDEX && attrIsContinuous.get(i)) {
                dataset = discretizer.discretize(NUMBER_OF_BINS, dataset, i);
            }
        }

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

    private static ArrayList<Boolean> findContinuousAttributes(List<Object[]> dataset, int labelIndex) {
        ArrayList<Boolean> result = new ArrayList<>();

        int numberOfAttributes = dataset.get(0).length;

        for (int i = 0; i < numberOfAttributes; i++) {
            // Das Label wird nie als kontinuierliches Attribut behandelt.
            if (i == labelIndex) {
                result.add(false);
            } else {
                result.add(isNumericColumn(dataset, i));
            }
        }

        return result;
    }

    private static boolean isNumericColumn(List<Object[]> dataset, int attributeIndex) {
        for (Object[] row : dataset) {
            String value = String.valueOf(row[attributeIndex]);

            if (value.isEmpty()) {
                return false;
            }

            try {
                Double.parseDouble(value);
            } catch (NumberFormatException e) {
                return false;
            }
        }

        return true;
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

    private static String convertAgeToDays(String ageValue) {
        ageValue = clean(ageValue).toLowerCase();

        if (ageValue.isEmpty()) {
            return "";
        }

        String[] parts = ageValue.split(" ");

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
        int days;

        if (unit.startsWith("day")) {
            days = number;
        } else if (unit.startsWith("week")) {
            days = number * 7;
        } else if (unit.startsWith("month")) {
            days = number * 30;
        } else if (unit.startsWith("year")) {
            days = number * 365;
        } else {
            return "";
        }

        return String.valueOf(days);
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

        if (colors.length == 2) {
            return "Zweifarbig";
        }

        return "Mehrfarbig";
    }

    private static String ageToDays(String value) {
        value = clean(value).toLowerCase();

        if (value.isEmpty()) {
            return "0";
        }

        String[] parts = value.split(" ");

        if (parts.length < 2) {
            return "0";
        }

        int number;

        try {
            number = Integer.parseInt(parts[0]);
        } catch (NumberFormatException e) {
            return "0";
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

}
