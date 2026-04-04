package com.heuristics;

import com.solutioninstance.Coordinate;
import com.solutioninstance.Solution;
import com.solutioninstance.SolutionInstance;
import com.solutioninstance.ObjectiveFunction;
import com.heuristics.drone.DroneGreedyInsertion;
import com.heuristics.truck.TruckNearestNeighbour;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Improved K-Means clustering for delivery locations.
 */
public class KMeansClustering {
    private final Random random;
    private final SolutionInstance instance;
    private final ObjectiveFunction objectiveFunction;
    private final int maxIterations = 100;

    public KMeansClustering(Random random,
                            ObjectiveFunction objectiveFunction,
                            SolutionInstance instance) {
        this.random = random;
        this.instance = instance;
        this.objectiveFunction = objectiveFunction;
    }

    /**
     * Performs K-Means clustering and returns an array of Solutions,
     * each initialized by truck NN then drone greedy insertion.
     */
    public Solution[] selectClusters(int k) {
        // Run k-means and get cluster assignments
        List<List<Integer>> clusters = runKMeans(k);

        TruckNearestNeighbour tnn = new TruckNearestNeighbour(random, objectiveFunction, instance);
        DroneGreedyInsertion dgi = new DroneGreedyInsertion(random, objectiveFunction, instance);

        Solution[] solutions = new Solution[k];
        for (int i = 0; i < k; i++) {
            List<Integer> clusterPoints = clusters.get(i);
            // Build initial truck route for this cluster
            Solution sol = tnn.initialiseTruckNearestNeighbourSolution(new ArrayList<>(clusterPoints));
            // Insert drone deliveries
            solutions[i] = dgi.insertDroneNodes(sol.getRepresentation());
        }
        return solutions;
    }

    /**
     * Core K-Means algorithm: assigns points to k clusters.
     */
    private List<List<Integer>> runKMeans(int k) {
        int n = instance.getNumberOfLocations();
        // Initialize centroids at random locations
        Coordinate[] centroids = new Coordinate[k];
        for (int i = 0; i < k; i++) {
            int idx = random.nextInt(n);
            centroids[i] = instance.getNodeForDelivery(idx);
        }

        int[] labels = new int[n];
        boolean changed;
        int iter = 0;

        do {
            changed = false;
            // Assignment step
            for (int i = 0; i < n; i++) {
                Coordinate p = instance.getNodeForDelivery(i);
                int best = 0;
                double bestDist = distance(p, centroids[0]);
                for (int j = 1; j < k; j++) {
                    double d = distance(p, centroids[j]);
                    if (d < bestDist) {
                        bestDist = d;
                        best = j;
                    }
                }
                if (labels[i] != best) {
                    changed = true;
                    labels[i] = best;
                }
            }

            // Update step
            Coordinate[] newCentroids = new Coordinate[k];
            int[] counts = new int[k];
            int[] sumX = new int[k];
            int[] sumY = new int[k];

            for (int i = 0; i < n; i++) {
                int c = labels[i];
                Coordinate p = instance.getNodeForDelivery(i);
                sumX[c] += p.getX();
                sumY[c] += p.getY();
                counts[c]++;
            }
            for (int j = 0; j < k; j++) {
                if (counts[j] > 0) {
                    newCentroids[j] = new Coordinate(sumX[j]/counts[j], sumY[j]/counts[j]);
                } else {
                    // reinitialize empty cluster to random point
                    int idx = random.nextInt(n);
                    newCentroids[j] = instance.getNodeForDelivery(idx);
                }
            }

            // Check convergence
            for (int j = 0; j < k; j++) {
                if (!centroids[j].equals(newCentroids[j])) {
                    changed = true;
                    break;
                }
            }
            centroids = newCentroids;
        } while (changed && ++iter < maxIterations);

        // Collect points into lists
        List<List<Integer>> clusters = new ArrayList<>();
        for (int j = 0; j < k; j++) clusters.add(new ArrayList<>());
        for (int i = 0; i < n; i++) {
            clusters.get(labels[i]).add(i);
        }
        return clusters;
    }

    /**
     * Euclidean distance between two coordinates.
     */
    private double distance(Coordinate a, Coordinate b) {
        double dx = a.getX() - b.getX();
        double dy = a.getY() - b.getY();
        return Math.hypot(dx, dy);
    }
}