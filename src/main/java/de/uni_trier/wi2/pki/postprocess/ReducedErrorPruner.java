package de.uni_trier.wi2.pki.postprocess;

import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.tree.DecisionTreeLeafNode;
import de.uni_trier.wi2.pki.tree.DecisionTreeNode;
import de.uni_trier.wi2.pki.util.ID3Utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Prunes a trained decision tree in a post-pruning way.
 */
public class ReducedErrorPruner {

    /**
     * The starting classification accuracy.
     */
    private double classificationAccuracy;

    /**
     * The decision tree along the pruning procedure.
     */
    private DecisionTree decisionTree;

    /**
     * Prunes the given decision tree in-place.
     *
     * @param trainedDecisionTree The decision tree to prune.
     * @param validationExamples  the examples to validate the pruning with.
     * @param labelAttributeId    The label attribute.
     */
    public void prune(DecisionTree trainedDecisionTree, Collection<Object[]> validationExamples, int labelAttributeId) {

        // Ohne Baum oder Pruning-Daten kann man nicht prunen.
        if (trainedDecisionTree == null || validationExamples == null || validationExamples.isEmpty()) {
            return;
        }

        // Baum merken, damit die Accuracy nach jedem Versuch neu berechnet werden kann.
        decisionTree = trainedDecisionTree;

        // Accuracy vor dem Pruning speichern.
        classificationAccuracy = ID3Utils.getClassificationAccuracy(
                decisionTree,
                validationExamples,
                labelAttributeId
        );

        pruneTree(trainedDecisionTree, validationExamples, labelAttributeId);
    }

    /**
     * Recursive method for pruning the tree along certain paths.
     *
     * @param currentDecisionTreeNode the current tree node to start from.
     * @param validationExamples      the validation examples.
     * @param labelAttributeIndex     the label attribute index
     */
    private void pruneTree(DecisionTreeNode currentDecisionTreeNode, Collection<Object[]> validationExamples, int labelAttributeIndex) {

        // Blaetter koennen nicht weiter gekuerzt werden.
        if (currentDecisionTreeNode == null || currentDecisionTreeNode.isLeafNode()) {
            return;
        }

        // Keys kopieren, weil sich die Splits beim Pruning aendern koennen.
        List<String> splitKeys = new ArrayList<>(currentDecisionTreeNode.getSplits().keySet());

        // Erst die Kinder pruefen, damit von unten nach oben gepruned wird.
        for (String key : splitKeys) {
            DecisionTreeNode child = currentDecisionTreeNode.getSplits().get(key);
            pruneTree(child, validationExamples, labelAttributeIndex);
        }

        // Die Wurzel wird hier nicht ersetzt.
        if (currentDecisionTreeNode.getParent() == null) {
            return;
        }

        // Ohne Beispiele kann keine Mehrheitsklasse bestimmt werden.
        if (currentDecisionTreeNode.getElements() == null || currentDecisionTreeNode.getElements().isEmpty()) {
            return;
        }

        // Das neue Blatt bekommt die haeufigste Klasse an diesem Knoten.
        String leafLabel = ID3Utils.getDominantClass(
                currentDecisionTreeNode.getElements(),
                labelAttributeIndex
        );

        DecisionTreeNode parent = currentDecisionTreeNode.getParent();

        // Herausfinden, unter welchem Split-Wert der aktuelle Knoten haengt.
        String splitValue = null;

        for (String key : parent.getSplits().keySet()) {
            if (parent.getSplits().get(key) == currentDecisionTreeNode) {
                splitValue = key;
                break;
            }
        }

        if (splitValue == null) {
            return;
        }

        // Alten Teilbaum merken, falls das Pruning schlechter wird.
        DecisionTreeNode oldSubtree = parent.getSplits().get(splitValue);

        // Teilbaum testweise durch ein Blatt ersetzen.
        DecisionTreeLeafNode newLeaf = new DecisionTreeLeafNode(
                parent,
                currentDecisionTreeNode.getElements(),
                leafLabel
        );

        parent.getSplits().put(splitValue, newLeaf);

        // Accuracy nach dem testweisen Pruning berechnen.
        double newAccuracy = ID3Utils.getClassificationAccuracy(
                decisionTree,
                validationExamples,
                labelAttributeIndex
        );

        // Wenn die Accuracy gleich bleibt oder besser wird, behalten wir das Pruning.
        if (newAccuracy >= classificationAccuracy) {
            classificationAccuracy = newAccuracy;
        } else {
            // Wenn es schlechter wird, setzen wir den alten Teilbaum wieder ein.
            parent.getSplits().put(splitValue, oldSubtree);
        }
    }
}
