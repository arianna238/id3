package de.uni_trier.wi2.pki.postprocess;

import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.util.ID3Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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

        // Cross-Validation braucht gültige Daten, eine Trainingsfunktion und mindestens zwei Folds
        if (dataset == null || dataset.size() < 2 || trainFunction == null || numFolds < 2) {
            throw new IllegalArgumentException("Cross-validation nicht moeglich.");
        }

        // Nicht mehr Folds als Datensätze benutzen
        if (numFolds > dataset.size()) {
            numFolds = dataset.size();
        }

        // Kopie erstellen, damit der originale Datensatz nicht verändert wird
        List<Object[]> shuffledDataset = new ArrayList<>(dataset);

        // Daten mischen, damit die Aufteilung nicht von der ursprünglichen Reihenfolge abhängt
        java.util.Collections.shuffle(shuffledDataset, new java.util.Random(42));

        List<List<Object[]>> folds = new ArrayList<>();

        // Leere Folds erstellen
        for (int i = 0; i < numFolds; i++) {
            folds.add(new ArrayList<>());
        }

        // Beispiele gleichmäßig auf die Folds verteilen
        for (int i = 0; i < shuffledDataset.size(); i++) {
            int foldIndex = i % numFolds;
            folds.get(foldIndex).add(shuffledDataset.get(i));
        }

        double accuracySum = 0.0;

        // Jeder Fold wird einmal als Testmenge verwendet
        for (int i = 0; i < numFolds; i++) {
            List<Object[]> testData = folds.get(i);
            List<Object[]> trainData = new ArrayList<>();

            // Alle anderen Folds werden als Trainingsmenge benutzt
            for (int j = 0; j < numFolds; j++) {
                if (j != i) {
                    trainData.addAll(folds.get(j));
                }
            }

            System.out.println("Starte Training fuer Fold " + (i + 1));

            // Mit den Trainingsdaten ein Baum erstellen
            DecisionTree currentTree = trainFunction.apply(trainData, labelAttribute);

            System.out.println("Training fuer Fold " + (i + 1) + " fertig.");

            // Prüfen, wie gut der Baum auf dem Test-Fold ist
            double accuracy = ID3Utils.getClassificationAccuracy(currentTree, testData, labelAttribute);

            accuracySum += accuracy;

            System.out.println("Fold " + (i + 1) + " accuracy: " + formatAccuracy(accuracy));
        }

        // Durchschnittliche Accuracy über alle Folds berechnen
        double averageAccuracy = accuracySum / numFolds;

        System.out.println("Durchschnittliche Classification Accuracy: " + formatAccuracy(averageAccuracy));
        System.out.println("Trainiere finales Modell mit allen Daten.");

        // Ein finales Modell mit dem ganzen Datensatz trainieren
        DecisionTree finalModel = trainFunction.apply(dataset, labelAttribute);

        System.out.println("Finales Modell wurde trainiert.");

        return finalModel;
    }
    private static String formatAccuracy(double accuracy) {
        return String.format(Locale.GERMANY, "%.3f %%", accuracy * 100);
    }
}