package de.uni_trier.wi2.pki.io;

import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.tree.DecisionTreeLeafNode;
import de.uni_trier.wi2.pki.tree.DecisionTreeNode;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Serializes the decision tree in form of an XML structure.
 */
public class XMLWriter {

    public static final String N_DECISION_TREE = "DecisionTree";
    public static final String N_NODE = "Node";
    public static final String N_IF = "IF";
    public static final String N_LEAF_NODE = "LeafNode";

    public static final String A_ATTRIBUTE = "attributeIndex";
    public static final String A_VALUE = "value";
    public static final String A_CLASS = "class";

    /**
     * Serialize decision tree to specified path.
     *
     * @param path         the path to write to.
     * @param decisionTree the tree to serialize.
     * @throws IOException if something goes wrong.
     */
    public static void writeXML(String path, DecisionTree decisionTree) throws IOException {
        FileOutputStream outputStream = new FileOutputStream(path);

        writeXML(outputStream, decisionTree);

        outputStream.close();

    }

    /**
     * Serialize decision tree to the specified output stream.
     *
     * @param outputStream the stream to write to.
     * @param decisionTree the tree to serialize.
     */
    public static void writeXML(OutputStream outputStream, DecisionTree decisionTree) {
        Element rootElement = new Element(N_DECISION_TREE);
        Document document = new Document(rootElement);

        addNode(decisionTree, rootElement);

        XMLOutputter outputter = new XMLOutputter();
        outputter.setFormat(Format.getPrettyFormat());

        try {
            outputter.output(document, outputStream);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Recursively adds nodes to the tree by being called for every subtree.
     *
     * @param decTreeNode   the decision tree node representing a subtree.
     * @param xmlParentElem the parent element in the XML to append to.
     */
    private static void addNode(DecisionTreeNode decTreeNode, Element xmlParentElem) {
        // Ein LeafNode ist ein Blatt im Baum.
        // Dort steht die fertige Vorhersage, z.B. True oder False.
        if (decTreeNode instanceof DecisionTreeLeafNode) {
            DecisionTreeLeafNode leafNode = (DecisionTreeLeafNode) decTreeNode;

            Element leafElement = new Element(N_LEAF_NODE);
            leafElement.setAttribute(A_CLASS, leafNode.getLabelClass());

            xmlParentElem.addContent(leafElement);
        } else {
            // Ein normaler Node ist eine Frage nach einem Attribut.
            // attributeIndex sagt, welches Merkmal geprueft wird.
            Element nodeElement = new Element(N_NODE);
            nodeElement.setAttribute(A_ATTRIBUTE, String.valueOf(decTreeNode.getAttributeIndex()));

            xmlParentElem.addContent(nodeElement);

            // Jeder Split ist ein moeglicher Wert dieses Attributs.
            // Daraus wird im XML ein IF-Zweig.
            for (Map.Entry<String, DecisionTreeNode> split : decTreeNode.getSplits().entrySet()) {
                Element ifElement = new Element(N_IF);
                ifElement.setAttribute(A_VALUE, split.getKey());

                nodeElement.addContent(ifElement);

                // Danach wird der Kindknoten unter diesem IF-Zweig eingefuegt.
                addNode(split.getValue(), ifElement);
            }
        }
    }
}