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

        if (dataset == null || dataset.isEmpty() || trainFunction == null || numFolds < 2) {
            throw new IllegalArgumentException("Cross-validation nicht moeglich.");
        }

        if (numFolds > dataset.size()) {
            numFolds = dataset.size();
        }

        List<List<Object[]>> folds = new ArrayList<>();

        // Leere Folds erstellen
        for (int i = 0; i < numFolds; i++) {
            folds.add(new ArrayList<>());
        }

        // Beispiele gleichmaessig auf die Folds verteilen
        for (int i = 0; i < dataset.size(); i++) {
            int foldIndex = i % numFolds;
            folds.get(foldIndex).add(dataset.get(i));
        }

        double accuracySum = 0.0;

        // Jeder Fold ist einmal Testmenge
        for (int i = 0; i < numFolds; i++) {
            List<Object[]> testData = folds.get(i);
            List<Object[]> trainData = new ArrayList<>();

            // Alle anderen Folds sind Trainingsmenge
            for (int j = 0; j < numFolds; j++) {
                if (j != i) {
                    trainData.addAll(folds.get(j));
                }
            }

            DecisionTree currentTree = trainFunction.apply(trainData, labelAttribute);
            double accuracy = ID3Utils.getClassificationAccuracy(currentTree, testData, labelAttribute);

            accuracySum += accuracy;

            System.out.println("Fold " + (i + 1) + " accuracy: " + accuracy);
        }

        // Durchschnitt wie in der Vorlesung berechnen
        double accuracyBestModel = accuracySum / numFolds;

        // Die Methode muss einen DecisionTree zurueckgeben.
        // Deshalb trainieren wir am Ende einen Baum mit allen Daten.
        DecisionTree bestModel = trainFunction.apply(dataset, labelAttribute);

        System.out.println("Classification accuracy of best model: " + accuracyBestModel);
        return bestModel;
    }
}