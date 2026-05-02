package de.uni_trier.wi2.pki.tree;

import java.util.Collection;
import java.util.HashMap;
import java.util.Random;

/**
 * Class for representing a node in the decision tree.
 */
public class DecisionTreeNode {

    /**
     * Constructor for decision tree node.
     *
     * @param parent         Parent node of current node.
     * @param elements       Elements for current node.
     * @param attributeIndex Index for current attribute.
     */

    public DecisionTreeNode(DecisionTreeNode parent, Collection<Object[]> elements, int attributeIndex) {
        this.parent = parent;
        this.attributeIndex = attributeIndex;
        this.elements = elements;
        splits = new HashMap<>();
    }

    // TODO: Nicht im Baum zwischenspeichern
    private Collection<Object[]> elements;

    /**
     * The parent node in the decision tree.
     */
    protected DecisionTreeNode parent;

    /**
     * The attribute index to check.
     */
    protected int attributeIndex;

    /**
     * The checked split condition values and the nodes for these conditions.
     */
    HashMap<String, DecisionTreeNode> splits;

    /**
     * Adds a split to the current node.
     *
     * @param Object           CSV attribute for which a split is made.
     * @param decisionTreeNode Child decision tree node.
     */

    public void addSplit(String Object, DecisionTreeNode decisionTreeNode) {
        splits.put(Object, decisionTreeNode);
    }

    /**
     * Returns the leaf node used for classification.
     *
     * @param example the attributes of a single example.
     * @return the leaf node.
     */
    protected DecisionTreeNode getClassificationNode(Object[] example) {
        // Wenn der Knoten keine Kinder hat, sind wir bei einem Blatt
        if (isLeafNode()) {
            return this;
        }
            // Falls kein richtiges Attribut gespeichert ist, nehmen wir einen vorhandenen Kindknoten
            // Das ist z.B. fuer einfache Sonderfaelle hilfreich
            if (attributeIndex < 0) {
                return getFallbackNode(example);
            }

            // Falls das Beispiel nicht passt, nehmen wir auch einen vorhandenen Kindknoten
            if (example == null || attributeIndex >= example.length) {
                return getFallbackNode(example);
            }

            String attributeValue = String.valueOf(example[attributeIndex]);
            DecisionTreeNode nextNode = splits.get(attributeValue);

            // Falls der Wert nicht im Baum vorkommt
            if (nextNode == null) {
                return getFallbackNode(example);
            }

            return nextNode.getClassificationNode(example);
        }
        //Hilfsmethode, falls kein passender Zweig gefunden wird
        // Wir nehmen einfach den ersten vorhandenen Zweig
        // Danach laufen wir weiter, bis ein Blatt gefunden wird

    private DecisionTreeNode getFallbackNode(Object[] example) {

        for (DecisionTreeNode child : splits.values()) {
                return child.getClassificationNode(example);
            }

            return this;
        }

        /**
         * Returns the index of the attribute used in the current node.
         *
         * @return Index of the attribute used in the current node.
         */
        public int getAttributeIndex () {
            return attributeIndex;
        }

        /**
         * Returns parent node of current node.
         *
         * @return Parent node of current node.
         */
        public DecisionTreeNode getParent () {
            return parent;
        }

        /**
         * Returns the checked split condition values and the nodes for these conditions.
         *
         * @return The checked split condition values and the nodes for these conditions.
         */
        public HashMap<String, DecisionTreeNode> getSplits () {
            return splits;
        }

        /**
         * Returns elements of current node.
         *
         * @return Elements of current node.
         */

        public Collection<Object[]> getElements () {
            return elements;
        }

        /**
         * Checks if current node is a leaf node.
         *
         * @return True, if leaf node.
         */
        public boolean isLeafNode () {
            return splits == null || splits.isEmpty();
        }

    }


