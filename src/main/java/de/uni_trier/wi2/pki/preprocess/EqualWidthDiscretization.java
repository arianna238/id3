package de.uni_trier.wi2.pki.preprocess;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
    @Override
    public List<Object[]> discretize(int numberOfBins, List<Object[]> examples, int attributeId) {
        // Prüfen, ob die Eingaben gültig sind
        if (!ensureQualityStandards(examples, numberOfBins, attributeId)) {
            return new ArrayList<>();
        }

        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;

        // Max und Min des Attributes finden
        for (Object[] example : examples) {
            double value = Double.parseDouble(example[attributeId].toString());
            min = Math.min(min, value);
            max = Math.max(max, value);
        }

        double width = (max - min) / numberOfBins;

        List<Object[]> result = new ArrayList<>();

        for (Object[] example : examples) {
            // Beispiel kopieren, sodass die Originaldaten nicht verändert werden
            Object[] copy = Arrays.copyOf(example, example.length);
            double value = Double.parseDouble(example[attributeId].toString());

            int bin;

            if (width == 0) {
                // Wenn alle Werte gleich sind, kommen sie alle in denselben Bin
                bin = 0;
            } else {
                // Passenden Bin für den aktuellen Wert berechnen
                bin = (int) ((value - min) / width);
                // Der größte Wert kann halt auch mal direkt hinter dem letzten Bin landen.
                if (bin >= numberOfBins) {
                    bin = numberOfBins - 1;
                }
            }

            copy[attributeId] = "bin_" + bin;
            result.add(copy);
        }

        return result;
    }
}
