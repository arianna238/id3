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
    private static final String FILE_NAME = "Austin_Animal_Center.csv";

    public static void main(String[] args) {

        final String DELIMITER = ",";
        final int LABEL_ATTR_INDEX = 3;
        final int NUMBER_OF_BINS = 4;
        final int NUMBER_OF_FOLDS = 5;

        // CSV einlesen
        List<String[]> parsedLines;
        try {
            parsedLines = CSVReader.readCsvToArray("target/classes/" + FILE_NAME, DELIMITER, true);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        if (parsedLines == null || parsedLines.isEmpty()) {
            System.out.println("Keine Daten gefunden.");
            return;
        }

        // CSV-Zeilen in Object[] umwandeln.
        // Wir benutzen nur wenige sinnvolle Spalten.
// 0 = Animal Type
// 1 = Sex upon Outcome
// 2 = Age upon Outcome
// 3 = Outcome Type -> Label
        int[] usedColumns = {7, 8, 9, 5};

        List<Object[]> dataset = new ArrayList<>();

        for (String[] line : parsedLines) {
            // Falls eine Zeile kaputt oder zu kurz ist, ueberspringen wir sie.
            if (line.length < 12) {
                continue;
            }

            Object[] row = new Object[usedColumns.length];

            for (int i = 0; i < usedColumns.length; i++) {
                row[i] = clean(line[usedColumns[i]]);
            }

            // Zeilen ohne Label werden nicht benutzt.
            if (!String.valueOf(row[LABEL_ATTR_INDEX]).isEmpty()) {
                dataset.add(row);
            }
        }

        if (dataset.isEmpty()) {
            System.out.println("Es gibt keine Datensaetze mit gueltigem Label.");
            return;
        }

        // Automatisch erkennen, welche Attribute numerisch sind.
        ArrayList<Boolean> attrIsContinuous = findContinuousAttributes(dataset, LABEL_ATTR_INDEX);

        // Aufgabe 1b: numerische Attribute diskretisieren.
        BinningDiscretizer discretizer = new EqualWidthDiscretization();

        for (int i = 0; i < attrIsContinuous.size(); i++) {
            if (i != LABEL_ATTR_INDEX && attrIsContinuous.get(i)) {
                dataset = discretizer.discretize(NUMBER_OF_BINS, dataset, i);
            }
        }

        // Aufgabe 2: Cross-Validation ohne Pruning.
        System.out.println("Cross-Validation ohne Pruning:");
        DecisionTree treeWithoutPruning = CrossValidator.performCrossValidation(
                dataset,
                LABEL_ATTR_INDEX,
//                ID3Utils::createTree,
                (data, label) -> ID3Utils.createTree(data, label, 6),

                NUMBER_OF_FOLDS
        );

        // Aufgabe 3a: Cross-Validation mit Reduced Error Pruning.
        // In createTreeWithPruning werden 20 Prozent der Trainingsdaten
        // nur fuer das Pruning abgetrennt.
        System.out.println("Cross-Validation mit Pruning:");
        DecisionTree treeWithPruning = CrossValidator.performCrossValidation(
                dataset,
                LABEL_ATTR_INDEX,
                Main::createTreeWithPruning,
                NUMBER_OF_FOLDS
        );

        // Baeume als XML speichern.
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
            return ID3Utils.createTree(dataset, labelAttributeIndex, 6);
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

        for (int i = 0; i < shuffledDataset.size(); i++) {
            if (i < pruningSize) {
                pruningData.add(shuffledDataset.get(i));
            } else {
                trainingData.add(shuffledDataset.get(i));
            }
        }

        // Baum nur mit den Trainingsdaten bauen.
        // Die Tiefe wird begrenzt, damit ID3 nicht zu gross/langsam wird.
        DecisionTree tree = ID3Utils.createTree(trainingData, labelAttributeIndex, 4);

        // Danach wird mit den Pruning-Daten gepruned.
        ReducedErrorPruner pruner = new ReducedErrorPruner();
        pruner.prune(tree, pruningData, labelAttributeIndex);

        return tree;
    }

    private static String clean(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\"", "").trim();
    }
}