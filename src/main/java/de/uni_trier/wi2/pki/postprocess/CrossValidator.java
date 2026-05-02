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
    public static DecisionTree performCrossValidation(List<Object[]> dataset, int labelAttribute,
                                                      BiFunction<List<Object[]>, Integer, DecisionTree> trainFunction,
                                                      int numFolds) {

        // Falls die Eingaben ungültig sind, kann keine Cross-Validation gemacht werden
        //brauchen wir das???
        if (dataset == null || dataset.isEmpty() || trainFunction == null || numFolds <= 1) {
            System.out.println("Cross-validation nicht moeglich.");
            return null;
        }

        // Falls mehr Folds als Datensatze gewünscht sind
        if (numFolds > dataset.size()) {
            numFolds = dataset.size();
        }

        int foldSize = dataset.size() / numFolds;

        DecisionTree bestModel = null;
        double accuracyBestModel = -1.0;

        for (int i = 0; i < numFolds; i++) {

            int start = i * foldSize;
            int end;

            // Der letzte Fold bekommt auch den Rest,
            // falls die Datensätze nicht genau teilbar sind
            if (i == numFolds - 1) {
                end = dataset.size();
            } else {
                end = (i + 1) * foldSize;
            }

            // Testdaten: aktueller Fold
            List<Object[]> testData = new ArrayList<>(dataset.subList(start, end));

            // Trainingsdaten: alles vor und nach dem aktuellen Fold
            List<Object[]> trainData = new ArrayList<>();
            trainData.addAll(dataset.subList(0, start));
            trainData.addAll(dataset.subList(end, dataset.size()));

            // Modell mit den Trainingsdaten trainieren
            DecisionTree model = trainFunction.apply(trainData, labelAttribute);

            // Genauigkeit auf den Testdaten berechnen
            double accuracy = ID3Utils.getClassificationAccuracy(model, testData, labelAttribute);

            System.out.println("Fold " + (i + 1) + " accuracy: " + accuracy);

            // Falls dieses Modell besser ist, merken wir es uns
            if (accuracy > accuracyBestModel) {
                accuracyBestModel = accuracy;
                bestModel = model;
            }
        }

        System.out.println("Classification accuracy of best model: " + accuracyBestModel);

        return bestModel;
    }
}