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

    /**
     * Performs comprehensive input verification.
     */
    protected boolean ensureQualityStandards(List<Object[]> examples, int numberOfBins, int attributeId) {
        if (!inspectExamplesExistence(examples)) {
            return false;
        }
        if (!inspectBinRequirements(numberOfBins, examples)) {
            return false;
        }
        if (!inspectAttributeValidity(attributeId, examples)) {
            return false;
        }
        return true;
    }
    /**
     * Checks if examples exist and have records.
     */
    private boolean inspectExamplesExistence(List<Object[]> examples) {

        if (examples == null) {
            System.err.println("Examples ist null");
            return false;
        }

        if (examples.isEmpty()) {
            System.err.println("Examples enthält keine Datensätze");
            return false;
        }


        return true;
    }

    /**
     * Checks bin requirements.
     */
    private boolean inspectBinRequirements(int numberOfBins, List<Object[]> examples) {
        if (numberOfBins <= 0) {
            System.err.println("NumberOfBins ist kleiner als 0");
            return false;
        }
        return true;
    }
    /**
     * Checks attribute index validity.
     */
    private boolean inspectAttributeValidity(int attributeId, List<Object[]> examples) {
        if (examples.isEmpty()) {
            return true;
        }
        if (attributeId < 0) {
            System.err.println("AttributeId darf nicht negativ sein");
            return false;
        }
        return true;
    }
}