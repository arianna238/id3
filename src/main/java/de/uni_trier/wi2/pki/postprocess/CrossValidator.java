package de.uni_trier.wi2.pki.postprocess;

import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.util.ID3Utils;

import java.util.ArrayList;
import java.util.Collections;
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
    public static DecisionTree performCrossValidation(List<Object[]> dataset, int labelAttribute,
                                                      BiFunction<List<Object[]>, Integer, DecisionTree> trainFunction,
                                                      int numFolds) {

        // Prüfen, ob Cross-Validation überhaupt möglich ist
        if (dataset == null || dataset.isEmpty() || trainFunction == null || numFolds <= 1) {
            throw new IllegalArgumentException("Cross-validation nicht moeglich.");
        }

        // Falls mehr Folds als Beispiele angegeben wurden
        if (numFolds > dataset.size()) {
            numFolds = dataset.size();
        }

        // Kopie erstellen, damit der originale Datensatz nicht verändert wird
        List<Object[]> shuffledDataset = new ArrayList<>(dataset);

        // Datensatz mischen, damit die Folds nicht von der Reihenfolge abhängen
        Collections.shuffle(shuffledDataset);

        int foldSize = shuffledDataset.size() / numFolds;

        DecisionTree bestModel = null;
        double accuracyBestModel = -1.0;

        for (int i = 0; i < numFolds; i++) {

            int start = i * foldSize;
            int end;

            // Der letzte Fold bekommt auch den Rest
            if (i == numFolds - 1) {
                end = shuffledDataset.size();
            } else {
                end = (i + 1) * foldSize;
            }

            // Testdaten sind der aktuelle Fold
            List<Object[]> testData = new ArrayList<>(shuffledDataset.subList(start, end));

            // Trainingsdaten sind alle Daten außer dem aktuellen Fold
            List<Object[]> trainData = new ArrayList<>();
            trainData.addAll(shuffledDataset.subList(0, start));
            trainData.addAll(shuffledDataset.subList(end, shuffledDataset.size()));

            // Baum mit Trainingsdaten lernen
            DecisionTree model = trainFunction.apply(trainData, labelAttribute);

            // Genauigkeit auf Testdaten berechnen
            double accuracy = ID3Utils.getClassificationAccuracy(model, testData, labelAttribute);

            System.out.println("Fold " + (i + 1) + " accuracy: " + accuracy);

            // Bestes Modell merken
            if (accuracy > accuracyBestModel) {
                accuracyBestModel = accuracy;
                bestModel = model;
            }
        }
        System.out.println("Classification accuracy of best model: " + accuracyBestModel);

        return bestModel;
    }
}