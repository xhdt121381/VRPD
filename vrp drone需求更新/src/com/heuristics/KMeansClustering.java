package com.heuristics;

import com.solutioninstance.Coordinate;
import com.solutioninstance.Solution;
import com.solutioninstance.SolutionInstance;
import com.solutioninstance.ObjectiveFunction;
import com.heuristics.drone.DroneGreedyInsertion;
import com.heuristics.truck.TruckNearestNeighbour;

import java.util.*;

import static com.Constants.custnum;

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
    public Map<Integer,Solution> selectClusters(int k) {
        // Run k-means and get cluster assignments
        Map<Integer,List<Integer>> clusters = runKMeans(k);
       /* System.out.println("cluster:\n"+clusters);*/

        TruckNearestNeighbour tnn = new TruckNearestNeighbour(random, objectiveFunction, instance);
        DroneGreedyInsertion dgi = new DroneGreedyInsertion(random, objectiveFunction, instance);

        Map<Integer,Solution> solutions = new HashMap<>();
        for (Map.Entry<Integer, List<Integer>> entry : clusters.entrySet()) {
            Integer clusterId = entry.getKey();          // 簇编号（例如 0, 1, 2,...）
            List<Integer> customerIndices = entry.getValue();  // 属于这个簇的客户编号列表
            Solution sol = tnn.initialiseTruckNearestNeighbourSolution(new ArrayList<>(customerIndices),clusterId);
            /*System.out.println("truck nearest neighbour:\n"+sol);*/
            solutions.put(clusterId,dgi.insertDroneNodes(sol.getRepresentation()));
            /*System.out.println("insert drone:\n"+solutions);*/
        }

        return solutions;
    }

    /**
     * Core K-Means algorithm: assigns points to k clusters.
     */
    private Map<Integer,List<Integer>> runKMeans(int k) {
        // Initialize centroids at random locations
        List<Integer> centerIds = new ArrayList<>(instance.getallcenter().keySet());
        Set<Coordinate> seenCoords = new HashSet<>();
        Coordinate[] centroids = new Coordinate[k];
        double eps = 1e-6;
        for (int i = 0; i < k; i++) {
            Integer centerId = centerIds.get(i);
            Coordinate orig = instance.getcenter(centerId);
            if (!seenCoords.contains(orig)) {
                // 第一次遇到这个精确坐标，照原样放进去
                centroids[i] = new Coordinate(orig.getX(), orig.getY());
                seenCoords.add(orig);
            } else {
                // 已经存在过完全相同的坐标，需要给它加一个极小偏移
                // 这里只示例在 x 方向加 eps，你也可以对 y 方向或两者同时加一个随机微扰
                centroids[i] = new Coordinate(orig.getX() + eps, orig.getY()+eps);
            }
        }
        Map<Integer,Integer> labels =new HashMap<>();
        Map<Integer,Coordinate> deliverynodes = instance.getalldeliverynode();
        for (Integer key : deliverynodes.keySet()) {
            labels.put(key, 0);
        }
        boolean changed;
        int iter = 0;
        ArrayList<Coordinate> finalcentroids = new ArrayList<>();
        do {
            changed = false;
            // Assignment step
            for (Map.Entry<Integer,Coordinate> entry: deliverynodes.entrySet())
            {
                Integer key = entry.getKey();
                Coordinate p = entry.getValue();
                int best = 0;
                double bestDist = Double.MAX_VALUE;
                for (int j = 0; j < k; j++) {
                    double d = distance(p, centroids[j]);
                    if (d < bestDist) {
                        bestDist = d;
                        best = j;
                    }
                }

                if (labels.get(key) != best) {
                    changed = true;
                    labels.put(key,best);
                }
            }

            // Update step
            Coordinate[] newCentroids = new Coordinate[k];
            int[] counts = new int[k];
            int[] sumX = new int[k];
            int[] sumY = new int[k];

            for (Map.Entry<Integer,Coordinate> entry: deliverynodes.entrySet())
            {
                Integer key = entry.getKey();
                Coordinate node = entry.getValue();
                int c = labels.get(key);
                Coordinate p = instance.getNodeForDelivery(key);
                sumX[c] += p.getX();
                sumY[c] += p.getY();
                counts[c]++;
            }
            for (int j = 0; j < k; j++) {
                if (counts[j] > 0) {
                    newCentroids[j] = new Coordinate(sumX[j]/counts[j], sumY[j]/counts[j]);
                } else {
                    List<Integer> keys = new ArrayList<>(deliverynodes.keySet());
                    int randomIndex = random.nextInt(keys.size());
                    Integer randomKey = keys.get(randomIndex);
                    newCentroids[j]  = deliverynodes.get(randomKey);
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
            finalcentroids=new ArrayList<>(Arrays.asList(newCentroids));
        } while (changed && ++iter < maxIterations);

        // Collect points into lists
        List<List<Integer>> clusters = new ArrayList<>();
        for (int j = 0; j < k; j++) clusters.add(new ArrayList<>());
        for (Map.Entry<Integer,Integer> entry: labels.entrySet())
        {
            Integer key = entry.getKey();
            Integer clusterindex = entry.getValue();
            clusters.get(clusterindex).add(key);
        }
        Map<Integer, List<Integer>> resultMap = new HashMap<>();
        for (int j = 0; j < k; j++) {
            Integer centerId = centerIds.get(j);
            Coordinate centerco = instance.getcenter(centerId);
            int cloestcentroidsindex = getcloestcentroidindex(centerco,finalcentroids);
            resultMap.put(centerId, clusters.get(cloestcentroidsindex));
            finalcentroids.remove(cloestcentroidsindex);
            clusters.remove(cloestcentroidsindex);
        }

        return resultMap;
    }
    private int getcloestcentroidindex(Coordinate centerco,ArrayList<Coordinate> finalcentroids){
        int cloest = -1;
        double cloestdistance= Double.MAX_VALUE;
        for (int i=0;i<finalcentroids.size();i++)
        {
            double distance= distance (centerco,finalcentroids.get(i));
            if (distance<cloestdistance)
            {
                cloest = i;
                cloestdistance=distance;
            }
        }
        return cloest;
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