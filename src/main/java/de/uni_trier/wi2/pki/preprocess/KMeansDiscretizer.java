package de.uni_trier.wi2.pki.preprocess;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Comparator;

/**
 * Class that holds logic for discretizing values using K-means clustering.
 */
public class KMeansDiscretizer extends BinningDiscretizer {

    private static final int MAX_ITERATIONS = 100;

    /**
     * Discretizes a collection of examples according to the number of bins (clusters) and the respective attribute ID.
     *
     * @param numberOfBins Specifies the number of numeric clusters that the data will be split up in.
     * @param examples     The list of examples to discretize.
     * @param attributeId  The ID of the attribute to discretize.
     * @return the list of discretized examples.
     */
    @Override
    public List<Object[]> discretize(int numberOfBins, List<Object[]> examples, int attributeId) {
        // Wir prüfen, ob die Eingaben gültig sind
        if (!ensureQualityStandards(examples, numberOfBins, attributeId)) {
            return new ArrayList<>();
        }

        int k = Math.min(numberOfBins, examples.size());

        double[] values = new double[examples.size()];

        for (int i = 0; i < examples.size(); i++) {
            values[i] = Double.parseDouble(examples.get(i)[attributeId].toString());
        }

        double[] centroids = initializeCentroids(values, k);
        int[] clusters = new int[values.length];

        // Am Anfang gehört noch kein Wert zu einem Cluster
        Arrays.fill(clusters, -1);

        // K-Means läuft so lange, bis sich nichts mehr ändert oder das Limit erreicht ist
        for (int iteration = 0; iteration < MAX_ITERATIONS; iteration++) {
            boolean changed = false;

            // Jeder Wert wird dem nächsten Zentrum zugeordnet
            for (int i = 0; i < values.length; i++) {
                int nearestIndex = findNearestCentroid(values[i], centroids);

                if (clusters[i] != nearestIndex) {
                    clusters[i] = nearestIndex;
                    changed = true;
                }
            }

            // Zentren werden anhand der aktuellen Cluster neu berechnet
            double[] newCentroids = calculateNewCentroids(values, clusters, centroids, k);
            centroids = newCentroids;

            if (!changed) {
                break;
            }
        }

        List<Object[]> result = new ArrayList<>();

        // Die Beispieldaten werden kopiert, damit die Originaldaten nicht verändert werden
        for (int i = 0; i < examples.size(); i++) {
            Object[] copy = Arrays.copyOf(examples.get(i), examples.get(i).length);
            copy[attributeId] = "cluster_" + clusters[i];
            result.add(copy);
        }

        return result;
    }

    /**
     * Initializes the centroids for the K-means algorithm.
     *
     * @param values The values to be clustered.
     * @param numberOfBins The number of clusters (centroids).
     * @return An array of initial centroids.
     */
    private double[] initializeCentroids(double[] values, int numberOfBins) {
        double[] sortedValues = Arrays.copyOf(values, values.length);
        Arrays.sort(sortedValues);

        double[] centroids = new double[numberOfBins];

        // Die Start-Zentren werden aus den sortierten Werten ausgewählt
        for (int i = 0; i < numberOfBins; i++) {
            int index = (int) ((long) i * sortedValues.length / numberOfBins);
            centroids[i] = sortedValues[index];
        }

        return centroids;
    }

    /**
     * Finds the nearest centroid for a given value.
     *
     * @param value The value to cluster.
     * @param centroids The array of centroid values.
     * @return The index of the nearest centroid.
     */
    private int findNearestCentroid(double value, double[] centroids) {
        int nearestIndex = 0;
        double nearestDistance = Math.abs(value - centroids[0]);

        // Alle Zentren durchgehen und den kleinsten Abstand suchen.
        for (int i = 1; i < centroids.length; i++) {
            double distance = Math.abs(value - centroids[i]);

            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearestIndex = i;
            }
        }

        // Am Ende wird der Index des naechsten Zentrums zurueckgegeben.
        return nearestIndex;
    }

    /**
     * Calculates new centroids based on current cluster assignments.
     *
     * @param values The original values.
     * @param clusters The current cluster assignments.
     * @param numberOfBins The number of clusters.
     * @return The recalculated centroids.
     */

    private double[] calculateNewCentroids(
            double[] values,
            int[] clusters,
            double[] oldCentroids,
            int numberOfBins)
    {
        double[] sums = new double[numberOfBins];
        int[] counts = new int[numberOfBins];
        double[] centroids = new double[numberOfBins];

        // Für jeden Cluster werden Summe und Anzahl der Werte gezählt
        for (int i = 0; i < values.length; i++) {
            int cluster = clusters[i];
            sums[cluster] += values[i];
            counts[cluster]++;
        }

        // Das neue Zentrum ist der Durchschnitt der Werte im Cluster
        for (int i = 0; i < numberOfBins; i++) {
            if (counts[i] == 0) {
                centroids[i] = oldCentroids[i];
            } else {
                centroids[i] = sums[i] / counts[i];
            }
        }

        return centroids;
    }
}