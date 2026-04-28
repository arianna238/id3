package de.uni_trier.wi2.pki.preprocess;

import java.io.Console;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Class that holds logic for discretizing values.
 */
public class EqualWidthDiscretization extends BinningDiscretizer {

    /**
     * Discretizes a collection of examples according to the number of bins and the respective attribute ID.
     *
     * @param numberOfBins Specifies the number of numeric ranges that the data will be split up in.
     * @param examples     The list of examples to discretize.
     * @param attributeId  The ID of the attribute to discretize.
     * @return the list of discretized examples.
     */


    public List<Object[]> discretize(int numberOfBins, List<Object[]> examples, int attributeId) {

        //min und max
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;

        for (Object[] example : examples){
            double val = Double.parseDouble(example[attributeId].toString());
            if (val < min) min = val;
            if (val > max) max = val;
        }

        double width = (max - min) / numberOfBins;

        List<Object[]> outputList = new ArrayList<>();

        for(Object[] example:examples){
            Object[] copy = Arrays.copyOf(example, example.length);
            double val = Double.parseDouble(example[attributeId].toString());

            int bin = (int) ((val - min) / width);
            if (bin >= numberOfBins) bin = numberOfBins - 1;

            copy[attributeId] = "bin_" + bin;
            outputList.add(copy);
        }
        return outputList;
    }
}
