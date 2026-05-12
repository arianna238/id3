package de.uni_trier.wi2.pki.util;

import java.util.*;

/**
 * Contains methods that help with computing the entropy.
 */
public class EntropyUtils {

    /**
     * Calculates the information gain for all attributes
     *
     * @param matrix     Matrix of the training data (example data), e.g. ArrayList<String[]>
     * @param labelIndex the index of the attribute that contains the class. If the dataset is [Temperature,Weather,PlayFootball] and you want to predict playing
     *                   football, than labelIndex is 2
     * @return the information gain for each attribute
     */
    public static List<Double> calcInformationGain(Collection<Object[]> matrix, int labelIndex) {
        List<Double> gains = new ArrayList<>();

        if (matrix == null || matrix.isEmpty()) {
            return gains;
        }

        int numberOfAttributes = matrix.iterator().next().length;

        // Alle Attribute durchgehen, aber das Label nicht berechnen
        for (int i = 0; i < numberOfAttributes; i++) {
            if (i != labelIndex) {
                double gain = calcInformationGainForAttribute(i, matrix, labelIndex);
                gains.add(gain);
            }
        }

        return gains;
    }

    /**
     * Calculates the information gain for the given attributes.
     *
     * @param attributeIndex the index of the attribute for which the entropy is to be calculated.
     * @param matrix         Matrix of the training data (example data), e.g. ArrayList<String[]>
     * @param labelIndex     the index of the attribute that contains the class. If the dataset is [Temperature,Weather,PlayFootball] and you want to predict playing
     *                       football, than labelIndex is 2
     * @return the information gain for a single attribute
     */
    public static double calcInformationGainForAttribute(int attributeIndex, Collection<Object[]> matrix, int labelIndex) {
        if (matrix == null || matrix.isEmpty()) {
            return 0.0;
        }

        // Entropie vor dem Split
        double entropy = calculateEntropy(getLabelCounts(matrix, labelIndex));

        // Entropie nach dem Split
        double restEntropy = calculateRestEntropyForAttribute(attributeIndex, matrix, labelIndex);

        return entropy - restEntropy;
    }

    /**
     * Calculates the entropy for the given parts of the classes. e.g. counts = [3,5] returns entropy 0.954434002924965.
     *
     * @param counts the list containing the sum for each label / value
     * @return the entropy for the given array
     */
    public static double calculateEntropy(long[] counts) {
        if (counts == null || counts.length == 0) {
            return 0.0;
        }

        long sum = 0;

        for (long count : counts) {
            sum += count;
        }

        if (sum == 0) {
            return 0.0;
        }

        double entropy = 0.0;

        // Formel aus der Vorlesung: - Summe p * log2(p)
        for (long count : counts) {
            if (count > 0) {
                double probability = (double) count / sum;
                entropy -= probability * (Math.log(probability) / Math.log(2));
            }
        }

        return entropy;
    }

    /**
     * Compute the rest entropy for a single attribute.
     *
     * @param attributeIndex the index of the attribute for which the entropy is to be calculated.
     * @param matrix         Matrix of the training data (example data), e.g. ArrayList<String[]>
     * @param labelIndex     the index of the attribute that contains the class. If the dataset is [Temperature,Weather,PlayFootball] and you want to predict playing
     *                       football, than labelIndex is 2
     * @return the rest entropy for a single attribute
     */
    public static double calculateRestEntropyForAttribute(int attributeIndex, Collection<Object[]> matrix, int labelIndex) {
        if (matrix == null || matrix.isEmpty()) {
            return 0.0;
        }

        Map<Object, Map<Object, Long>> labelCountsByAttributeValue = new HashMap<>();

        // In einem Durchlauf zaehlen:
        // Attributwert -> Klasse -> Anzahl
        for (Object[] row : matrix) {
            Object attributeValue = row[attributeIndex];
            Object label = row[labelIndex];

            Map<Object, Long> labelCounts = labelCountsByAttributeValue.computeIfAbsent(
                    attributeValue,
                    key -> new HashMap<>()
            );

            labelCounts.put(label, labelCounts.getOrDefault(label, 0L) + 1);
        }

        double restEntropy = 0.0;
        int totalRows = matrix.size();

        // Fuer jeden Attributwert die Entropie berechnen und gewichten
        for (Map<Object, Long> labelCounts : labelCountsByAttributeValue.values()) {
            long subsetSize = 0;

            for (long count : labelCounts.values()) {
                subsetSize += count;
            }

            long[] counts = new long[labelCounts.size()];
            int i = 0;

            for (long count : labelCounts.values()) {
                counts[i] = count;
                i++;
            }

            double subsetEntropy = calculateEntropy(counts);
            double weight = (double) subsetSize / totalRows;

            restEntropy += weight * subsetEntropy;
        }

        return restEntropy;
    }

    /**
     * Computes the entropy for an attribute value.
     *
     * @param attributeIndex the index of the attribute for which the entropy is to be calculated.
     * @param matrix         Matrix of the training data (example data), e.g. ArrayList<String[]>
     * @param value          attribute value (z.B. 'huge', 'small')
     * @param labelIndex     the index of the attribute that contains the class. If the dataset is [Temperature,Weather,PlayFootball] and you want to predict playing
     *                       football, than labelIndex is 2
     * @return the entropy an attribute value
     */
    public static double calculateEntropyForAttributeValue(int attributeIndex, Collection<Object[]> matrix, Object value, int labelIndex) {
        if (matrix == null || matrix.isEmpty()) {
            return 0.0;
        }

        Map<Object, Integer> labelCounts = new HashMap<>();

        // Nur Beispiele mit dem gesuchten Attributwert anschauen
        for (Object[] row : matrix) {
            if (Objects.equals(row[attributeIndex], value)) {
                Object label = row[labelIndex];
                labelCounts.put(label, labelCounts.getOrDefault(label, 0) + 1);
            }
        }

        long[] counts = new long[labelCounts.size()];
        int i = 0;

        for (Integer count : labelCounts.values()) {
            counts[i] = count;
            i++;
        }

        return calculateEntropy(counts);
    }

    private static long[] getLabelCounts(Collection<Object[]> matrix, int labelIndex) {
        Map<Object, Integer> labelCounts = new HashMap<>();

        // Klassen im ganzen Datensatz zaehlen
        for (Object[] row : matrix) {
            Object label = row[labelIndex];
            labelCounts.put(label, labelCounts.getOrDefault(label, 0) + 1);
        }

        long[] counts = new long[labelCounts.size()];
        int i = 0;

        for (Integer count : labelCounts.values()) {
            counts[i] = count;
            i++;
        }

        return counts;
    }
}
