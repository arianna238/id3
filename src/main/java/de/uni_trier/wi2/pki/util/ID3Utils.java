package de.uni_trier.wi2.pki.util;

import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.tree.DecisionTreeLeafNode;
import de.uni_trier.wi2.pki.tree.DecisionTreeNode;

import java.util.*;

/**
 * Utility class for creating a decision tree with the ID3 algorithm.
 */
public class ID3Utils {

    /**
     * Create the decision tree given the example and the index of the label attribute.
     *
     * @param examples   The examples to train with. This is a collection of arrays.
     * @param labelIndex The label of the attribute that should be used as an index.
     * @return The root node of the decision tree
     */
    public static DecisionTree createTree(Collection<Object[]> examples, int labelIndex) {
        return createTree(examples, labelIndex, -1);
    }

    /**
     * Create the decision tree given the example and the index of the label attribute.
     *
     * @param examples     The examples to train with. This is a collection of arrays.
     * @param labelIndex   The label of the attribute that should be used as an index.
     * @param maximumDepth Maximum depth of tree.
     * @return The root node of the decision tree
     */
    public static DecisionTree createTree(Collection<Object[]> examples, int labelIndex, int maximumDepth) {
        validateDataset(examples, labelIndex);
        return (DecisionTree) createTree(examples, labelIndex, maximumDepth, 1, null);
    }

    private static DecisionTreeNode createTree(Collection<Object[]> examples, int labelIndex, int maximumDepth,
                                               int currentDepth, DecisionTreeNode parent) {
        // Fall: Es gibt keine Beispiele.
        // Dann nehmen wir als Klasse die haeufigste Klasse vom Elternknoten.
        if (examples == null || examples.isEmpty()) {
            String label = "nicht bekannt";

            if (parent != null && parent.getElements() != null && !parent.getElements().isEmpty()) {
                label = getDominantClass(parent.getElements(), labelIndex);
            }


            return createLeaf(parent, examples, label);
        }

        // Die haeufigste Klasse merken wir uns, falls spaeter ein Blatt gebraucht wird.
        String dominantClass = getDominantClass(examples, labelIndex);

        // Wenn alle Beispiele dieselbe Klasse haben, wird ein Blatt erstellt.
        if (allExamplesSameClass(examples, labelIndex)) {
            return createLeaf(parent, examples, dominantClass);
        }

        // Zusaetzliche Abbruchbedingung: maximale Tiefe.
        if (maximumDepth > 0 && currentDepth >= maximumDepth) {
            return createLeaf(parent, examples, dominantClass);
        }

        // Bestes Attribut mit Information Gain suchen.
        int bestAttribute = selectEfficientAttribute(examples, labelIndex);

        // Falls kein Attribut mehr sinnvoll ist, erstellen wir ein Blatt.
        if (bestAttribute == -1) {
            return createLeaf(parent, examples, dominantClass);
        }

        double informationGain = EntropyUtils.calcInformationGainForAttribute(bestAttribute, examples, labelIndex);

        // Wenn der Information Gain 0 ist, bringt weiteres Splitten nichts.
        if (informationGain <= 0.0) {
            return createLeaf(parent, examples, dominantClass);
        }

        // Beispiele nach den Werten des besten Attributs aufteilen.
        Map<Object, List<Object[]>> partitions = new HashMap<>();

        for (Object[] example : examples) {
            Object value = example[bestAttribute];

            if (!partitions.containsKey(value)) {
                partitions.put(value, new ArrayList<>());
            }

            partitions.get(value).add(example);
        }

        // Wenn nur eine Partition entsteht, gibt es keine echte Aufteilung.
        if (partitions.size() <= 1) {
            return createLeaf(parent, examples, dominantClass);
        }

        DecisionTreeNode currentNode;

        if (parent == null) {
            currentNode = new DecisionTree(bestAttribute, examples);
        } else {
            currentNode = new DecisionTreeNode(parent, examples, bestAttribute);
        }

        // Fuer jede Partition rekursiv einen Unterbaum erzeugen.
        for (Object value : partitions.keySet()) {
            List<Object[]> subset = partitions.get(value);

            DecisionTreeNode childNode = createTree(
                    subset,
                    labelIndex,
                    maximumDepth,
                    currentDepth + 1,
                    currentNode
            );

            currentNode.addSplit(String.valueOf(value), childNode);
        }

        return currentNode;
    }

    /**
     * Selects the most efficient attribute.
     *
     * @param examples   The examples to train with. This is a collection of arrays.
     * @param labelIndex The label of the attribute that should be used as an index.
     * @return the index of the attribute to select next.
     */
    public static int selectEfficientAttribute(Collection<Object[]> examples, int labelIndex) {
        if (examples == null || examples.isEmpty()) {
            return -1;
        }

        int numberOfAttributes = examples.iterator().next().length;

        int bestAttribute = -1;
        double bestGain = 0.0;

        // Alle Attribute pruefen, aber das Label ueberspringen.
        for (int i = 0; i < numberOfAttributes; i++) {
            if (i == labelIndex) {
                continue;
            }

            double gain = EntropyUtils.calcInformationGainForAttribute(i, examples, labelIndex);

            if (gain > bestGain) {
                bestGain = gain;
                bestAttribute = i;
            }
        }

        return bestAttribute;
    }

    /**
     * Determines the dominant label type for the given examples.
     *
     * @param examples   the examples to evaluate.
     * @param labelIndex the label index
     * @return the class name of the dominant class.
     */
    public static String getDominantClass(Collection<Object[]> examples, int labelIndex) {
        if (examples == null || examples.isEmpty()) {
            return "Nicht bekannt";
        }

        Map<String, Integer> labelCounts = new HashMap<>();

        // Klassen zaehlen. Das funktioniert auch mit mehr als zwei Klassen.
        for (Object[] example : examples) {
            String label = String.valueOf(example[labelIndex]);

            if (!labelCounts.containsKey(label)) {
                labelCounts.put(label, 0);
            }

            labelCounts.put(label, labelCounts.get(label) + 1);
        }

        String mostCommonLabel = "Nicht bekannt";
        int highestCount = -1;

        // Klasse mit der hoechsten Anzahl bestimmen.
        for (String label : labelCounts.keySet()) {
            int count = labelCounts.get(label);

            if (count > highestCount) {
                highestCount = count;
                mostCommonLabel = label;
            }
        }

        return mostCommonLabel;
    }

    /**
     * Compute the classification accuracy for the given decision tree and the examples.
     *
     * @param decisionTree       the decision tree to use for predictions.
     * @param validationExamples the examples to evaluate.
     * @param labelIndex         the index of the label attribute.
     * @return the classification accuracy.
     */
    public static double getClassificationAccuracy(DecisionTree decisionTree, Collection<Object[]> validationExamples,
                                                   int labelIndex) {
        if (decisionTree == null || validationExamples == null || validationExamples.isEmpty()) {
            return 0.0;
        }

        int correct = 0;

        // Jede Vorhersage mit dem echten Label vergleichen.
        for (Object[] example : validationExamples) {
            String prediction = decisionTree.predict(example);
            String actualLabel = String.valueOf(example[labelIndex]);

            if (actualLabel.equals(prediction)) {
                correct++;
            }
        }

        return (double) correct / validationExamples.size();
    }

    private static boolean allExamplesSameClass(Collection<Object[]> examples, int labelIndex) {
        String firstLabel = String.valueOf(examples.iterator().next()[labelIndex]);

        for (Object[] example : examples) {
            String currentLabel = String.valueOf(example[labelIndex]);

            if (!firstLabel.equals(currentLabel)) {
                return false;
            }
        }

        return true;
    }

    private static DecisionTreeNode createLeaf(DecisionTreeNode parent, Collection<Object[]> examples, String label) {
        if (parent != null) {
            return new DecisionTreeLeafNode(parent, examples, label);
        }

        // Sonderfall: Der ganze Baum waere nur ein Blatt.
        DecisionTree tree = new DecisionTree(-1, examples);
        tree.addSplit("default", new DecisionTreeLeafNode(tree, examples, label));
        return tree;
    }

    //Hilfsmethode
    // Prüft, ob der Datensatz für ID3 geeignet ist
    private static void validateDataset(Collection<Object[]> examples, int labelIndex) {
        Object[] firstRow = examples.iterator().next();

        if (labelIndex < 0 || labelIndex >= firstRow.length) {
            throw new IllegalArgumentException("Der Index ist ungueltig.");
        }

        for (Object[] row : examples) {
            if (row == null || row.length != firstRow.length) {
                throw new IllegalArgumentException("Der Datensatz ist nicht einheitlich aufgebaut.");
            }

            if (row[labelIndex] == null || row[labelIndex].toString().trim().isEmpty()) {
                throw new IllegalArgumentException("Eine Zeile hat kein Label.");
            }
        }
    }
}