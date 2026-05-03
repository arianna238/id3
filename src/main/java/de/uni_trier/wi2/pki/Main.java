package de.uni_trier.wi2.pki;

import de.uni_trier.wi2.pki.io.CSVReader;
import de.uni_trier.wi2.pki.io.XMLWriter;
import de.uni_trier.wi2.pki.postprocess.CrossValidator;
import de.uni_trier.wi2.pki.postprocess.ReducedErrorPruner;
import de.uni_trier.wi2.pki.preprocess.BinningDiscretizer;
import de.uni_trier.wi2.pki.preprocess.EqualWidthDiscretization;
import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.util.EntropyUtils;
import de.uni_trier.wi2.pki.util.ID3Utils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Main {
    private static final String FILE_NAME = "Austin_Animal_Center.csv";

    public static void main(String[] args) {

        // CSV einlesen
        List<String[]> parsedLines;
        try {
            parsedLines = CSVReader.readCsvToArray("target/classes/" + FILE_NAME, ";", true);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        // define data types of the dataset
        ArrayList<Boolean> attrIsContinuous = new ArrayList<>();
        attrIsContinuous.add(0, true);
        attrIsContinuous.add(1, false);
        attrIsContinuous.add(2, false);
        attrIsContinuous.add(3, true);
        attrIsContinuous.add(4, true);
        attrIsContinuous.add(5, true);
        attrIsContinuous.add(6, true);
        attrIsContinuous.add(7, false);
        attrIsContinuous.add(8, false);
        attrIsContinuous.add(9, true);
        attrIsContinuous.add(10, false);

        // Train model, evaluate model, write XML, ...

        // CSV-Zeilen in Object[] umwandeln, weil ID3 mit Object[] arbeitet.
        List<Object[]> dataset = new ArrayList<>();
        for (String[] line : parsedLines) {
            dataset.add(line);
        }

        // In der Vorlage gibt es Attribute von 0 bis 10.
        // Das Label/Klassenattribut ist hier das letzte Attribut.
        int labelAttribute = 10;

        // Entscheidungsbaum mit ID3 erstellen.
        DecisionTree decisionTree = ID3Utils.createTree(dataset, labelAttribute);

        // Genauigkeit auf dem Datensatz berechnen.
        double accuracy = ID3Utils.getClassificationAccuracy(
                decisionTree,
                dataset,
                labelAttribute
        );

        System.out.println("Classification accuracy: " + accuracy);

        // Cross-Validation ausfuehren.
        DecisionTree bestTree = CrossValidator.performCrossValidation(
                dataset,
                labelAttribute,
                ID3Utils::createTree,
                5
        );

        // Falls Cross-Validation ein Modell liefert, nehmen wir dieses fuer die XML-Ausgabe.
        if (bestTree != null) {
            decisionTree = bestTree;
        }

        // Entscheidungsbaum als XML-Datei speichern.
        try {
            XMLWriter.writeXML("decision_tree.xml", decisionTree);
            System.out.println("XML-Datei wurde erstellt: decision_tree.xml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

//
//package de.uni_trier.wi2.pki;
//
//import de.uni_trier.wi2.pki.io.CSVReader;
//import de.uni_trier.wi2.pki.io.XMLWriter;
//import de.uni_trier.wi2.pki.postprocess.CrossValidator;
//import de.uni_trier.wi2.pki.postprocess.ReducedErrorPruner;
//import de.uni_trier.wi2.pki.preprocess.BinningDiscretizer;
//import de.uni_trier.wi2.pki.preprocess.EqualWidthDiscretization;
//import de.uni_trier.wi2.pki.tree.DecisionTree;
//import de.uni_trier.wi2.pki.util.EntropyUtils;
//import de.uni_trier.wi2.pki.util.ID3Utils;
//
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Objects;
//
//public class Main {
//
//    public static void main(String[] args) {
//        // some constants
//        final String FILE_NAME = "mycsv.csv";
//        final int LABEL_ATTR_INDEX = 10;
//        final String DELIMITER = ";";
//        final int NUMBER_OF_BINS = 4;
//        final int NUMBER_OF_FOLDS = 5;
//
//        // parse CSV data
//        List<String[]> parsedLines = null;
//        try {
//            parsedLines = CSVReader.readCsvToArray("target/classes/" + FILE_NAME, DELIMITER, true);
//        } catch (IOException e) {
//            e.printStackTrace();
//            return;
//        }
//
//        // define data types of the dataset
//        ArrayList<Boolean> attrIsContinuous = new ArrayList<>();
//        attrIsContinuous.add(0, true);
//        attrIsContinuous.add(1, false);
//        attrIsContinuous.add(2, false);
//        attrIsContinuous.add(3, true);
//        attrIsContinuous.add(4, true);
//        attrIsContinuous.add(5, true);
//        attrIsContinuous.add(6, true);
//        attrIsContinuous.add(7, false);
//        attrIsContinuous.add(8, false);
//        attrIsContinuous.add(9, true);
//        attrIsContinuous.add(10, false);
//
//        // Train model, evaluate model, write XML, ...
//
//        // CSV-Zeilen in Object[] umwandeln, weil ID3 mit Object[] arbeitet
//        List<Object[]> dataset = new ArrayList<>();
//        for (String[] line : parsedLines) {
//            Object[] row = new Object[line.length];
//
//            for (int i = 0; i < line.length; i++) {
//                row[i] = line[i];
//            }
//
//            dataset.add(row);
//        }
//
//        // Aufgabe 1b: kontinuierliche Attribute diskretisieren
//        BinningDiscretizer discretizer = new EqualWidthDiscretization();
//
//        for (int i = 0; i < attrIsContinuous.size(); i++) {
//            if (i != LABEL_ATTR_INDEX && attrIsContinuous.get(i)) {
//                // ensureQualityStandards(...) wird intern im Discretizer aufgerufen
//                dataset = discretizer.discretize(NUMBER_OF_BINS, dataset, i);
//            }
//        }
//
//        // Aufgabe 2a und 2b: ID3 lernen und per Cross-Validation bewerten
//        DecisionTree bestTree = CrossValidator.performCrossValidation(
//                dataset,
//                LABEL_ATTR_INDEX,
//                ID3Utils::createTree,
//                NUMBER_OF_FOLDS
//        );
//
//        // Aufgabe 2c: Entscheidungsbaum als XML speichern
//        try {
//            XMLWriter.writeXML("decision_tree.xml", bestTree);
//            System.out.println("XML-Datei wurde erstellt: decision_tree.xml");
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//}