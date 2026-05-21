package de.uni_trier.wi2.pki.preprocess;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Comparator;

/**
 * Class that holds logic for discretizing values.
 */
public class  EqualFrequencyDiscretization extends BinningDiscretizer {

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
        if (!ensureQualityStandards(examples, numberOfBins, attributeId)) {
            return new ArrayList<>();
        }

        List<IndexedExample> sortedExamples = new ArrayList<>();

        for (int i = 0; i < examples.size(); i++) {
            sortedExamples.add(new IndexedExample(i, examples.get(i)));
        }

        sortedExamples.sort(Comparator.comparingDouble(
                item -> Double.parseDouble(item.example[attributeId].toString())
        ));

        Object[][] discretizedExamples = new Object[examples.size()][];
        int numberOfExamples = examples.size();

        for (int i = 0; i < sortedExamples.size(); i++) {
            IndexedExample item = sortedExamples.get(i);
            Object[] copy = Arrays.copyOf(item.example, item.example.length);

            int bin = (int) ((long) i * numberOfBins / numberOfExamples);

            if (bin >= numberOfBins) {
                bin = numberOfBins - 1;
            }

            copy[attributeId] = "bin_" + bin;
            discretizedExamples[item.originalIndex] = copy;
        }

        List<Object[]> result = new ArrayList<>();

        for (Object[] example : discretizedExamples) {
            result.add(example);
        }

        return result;
    }

    private static class IndexedExample {
        private final int originalIndex;
        private final Object[] example;

        private IndexedExample(int originalIndex, Object[] example) {
            this.originalIndex = originalIndex;
            this.example = example;
        }
    }
}