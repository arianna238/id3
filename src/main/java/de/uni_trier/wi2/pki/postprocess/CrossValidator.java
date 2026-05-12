package de.uni_trier.wi2.pki.postprocess;

import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.util.ID3Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Contains util methods for performing a cross-validation.
 */
public class CrossValidator {

    /**
     * Performs a cross-validation with the specified dataset and the function to train the model.
     *
     * @param dataset        the complete dataset to use.
     * @param labelAttribute the label attribute.
     * @param trainFunction  the function to train the model with.
     * @param numFolds       the number of data folds.
     */
    public static DecisionTree performCrossValidation(List<Object[]> dataset, int labelAttribute, BiFunction<List<Object[]>, Integer, DecisionTree> trainFunction,
                                                      int numFolds) {

        // Cross-Validation braucht mindestens zwei Datensaetze und zwei Folds
        if (dataset == null || dataset.size() < 2 || trainFunction == null || numFolds < 2) {
            throw new IllegalArgumentException("Cross-validation nicht moeglich.");
        }

        // Wenn mehr Folds als Datensaetze angegeben wurden, wird numFolds angepasst
        if (numFolds > dataset.size()) {
            numFolds = dataset.size();
        }

        // Kopie erstellen, damit der originale Datensatz nicht veraendert wird
        List<Object[]> shuffledDataset = new ArrayList<>(dataset);

        // Daten mischen, damit die Folds nicht nur von der Reihenfolge abhaengen
        java.util.Collections.shuffle(shuffledDataset, new java.util.Random(42));

        List<List<Object[]>> folds = new ArrayList<>();

        // Leere Folds erstellen
        for (int i = 0; i < numFolds; i++) {
            folds.add(new ArrayList<>());
        }

        // Beispiele gleichmaessig auf die Folds verteilen
        for (int i = 0; i < shuffledDataset.size(); i++) {
            int foldIndex = i % numFolds;
            folds.get(foldIndex).add(shuffledDataset.get(i));
        }

        double accuracySum = 0.0;

        // Jeder Fold wird einmal als Testmenge benutzt
        for (int i = 0; i < numFolds; i++) {
            List<Object[]> testData = folds.get(i);
            List<Object[]> trainData = new ArrayList<>();

            // Alle anderen Folds sind Trainingsmenge
            for (int j = 0; j < numFolds; j++) {
                if (j != i) {
                    trainData.addAll(folds.get(j));
                }
            }

            //neu
            System.out.println("Starte Training fuer Fold " + (i + 1));

            // Baum mit den Trainingsdaten erstellen
            DecisionTree currentTree = trainFunction.apply(trainData, labelAttribute);

            //neu
            System.out.println("Training fuer Fold " + (i + 1) + " fertig.");

            // Accuracy auf dem aktuellen Test-Fold berechnen
            double accuracy = ID3Utils.getClassificationAccuracy(currentTree, testData, labelAttribute);

            accuracySum += accuracy;

            System.out.println("Fold " + (i + 1) + " accuracy: " + accuracy);
        }

        // Durchschnitt wie in der Vorlesung berechnen
        double accuracyBestModel = accuracySum / numFolds;

        System.out.println("Durchschnittliche Classification Accuracy: " + accuracyBestModel);
        System.out.println("Trainiere finales Modell mit allen Daten.");

        // Die Methode muss einen DecisionTree zurueckgeben.
        // Deshalb trainieren wir am Ende einen Baum mit allen Daten.
        DecisionTree bestModel = trainFunction.apply(dataset, labelAttribute);

        System.out.println("Classification accuracy of best model: " + accuracyBestModel);
        return bestModel;
    }
}