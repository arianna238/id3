package de.uni_trier.wi2.pki.preprocess;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Class that holds logic for discretizing values.
 */
public abstract class BinningDiscretizer {

    /**
     * Discretizes a collection of examples according to the number of bins and the respective attribute ID.
     *
     * @param numberOfBins Specifies the number of numeric ranges that the data will be split up in.
     * @param examples     The list of examples to discretize.
     * @param attributeId  The ID of the attribute to discretize.
     * @return the list of discretized examples.
     */
    public abstract List<Object[]> discretize(int numberOfBins, List<Object[]> examples, int attributeId);


    protected boolean ensureQualityStandards(List<Object[]> examples, int numberOfBins, int attributeId) {
        //Prüfen, ob überhaupt gültige Beispiele vorhanden sind
        if (!inspectExamples(examples)) {
            return false;
        }
        //Prüfen, ob die Anzahl der Bins passt
        if (!inspectBin(numberOfBins, examples)) {
            return false;
        }
        //Prüfen, ob die AttributeId gültig ist
        if (!inspectAttribute(attributeId, examples)) {
            return false;
        }
        return true;
    }

    //Prüfen, ob die Beispiel-Liste existiert und nicht leer ist
    private boolean inspectExamples(List<Object[]> examples) {
        if (examples == null) {
            System.err.println("Das Beispiel ist null");
            return false;
        }

        if (examples.isEmpty()) {
            System.err.println("Das Beispiel enthält keine Datensätze");
            return false;
        }

        return true;
    }

    //Prüfen, ob die angegebenen AttributeId im gültigen Bereich liegt
    private boolean inspectAttribute(int attributeId, List<Object[]> examples) {
        if (attributeId < 0) {
            System.err.println("AttributeId darf nicht negativ sein");
            return false;
        }

        int columns = examples.get(0).length;

        if (attributeId >= columns) {
            System.err.println("AttributeId ist zu gross");
            return false;
        }

        return true;
    }

    //Prüfen, ob die Anzahl der Bins sinnvoll ist
    private boolean inspectBin(int numberOfBins, List<Object[]> examples) {
        if (numberOfBins <= 0) {
            System.err.println("Anzahl von Bins muss groesser als 0 sein");
            return false;
        }

        if (numberOfBins > examples.size()) {
            System.err.println("Anzahl von Bins ist groesser als die Anzahl der Beispiele");
            return false;
        }

        return true;
    }
}