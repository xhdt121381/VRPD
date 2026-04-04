package com.heuristics.drone;

import com.solutioninstance.*;
import com.solutioninstance.ObjectiveFunction;

import java.io.IOException;
import java.util.*;

import static com.Constants.*;

public class DroneGreedyInsertion {
    private static final int ITERATIONS = 500;

    private final Random random;
    private final ObjectiveFunction objectiveFunction;
    private final SolutionInstance instance;

    public DroneGreedyInsertion(Random random,
                                ObjectiveFunction objectiveFunction,
                                SolutionInstance instance) {
        this.random = random;
        this.objectiveFunction = objectiveFunction;
        this.instance = instance;
    }



    public Solution insertDroneNodes(SolutionRepresentation rep) {
        int centerID=rep.getCenter();
        ArrayList<Integer> truckRoute = new ArrayList<>(rep.getTruckRep());
        ArrayList<DroneDeliveryRepresentation> droneTasks = new ArrayList<>();
        int lastDroneLandingIdx = -1;

        for (int iter = 0; iter < ITERATIONS; iter++) {
            // track best feasible insertion (even if time saving is negative)
            double bestdronetime = Double.POSITIVE_INFINITY;
            int bestTO = -1, bestLD = -1;
            List<Integer> bestDeliveries = Collections.emptyList();

            // 枚举下一次起飞点
            for (int takeOffIdx = lastDroneLandingIdx + 1;
                 takeOffIdx < truckRoute.size() - 1; takeOffIdx++) {

                int base = takeOffIdx + 1;
                int maxSize = Math.min(DRONE_CAPACITY, truckRoute.size() - base);
                List<List<Integer>> subsets = generateSubsets(maxSize);

                for (List<Integer> relIdxs : subsets) {
                    List<Integer> absIdxs = new ArrayList<>();
                    for (int r : relIdxs) absIdxs.add(base + r);

                    // 检查载重约束
                    double totalWeight = computePayloadWeight(truckRoute, absIdxs);
                    if (totalWeight > Dronemaxload) continue;

                    // 计算无人机飞行时间
                    double flightTime = computeDroneFlightTime(truckRoute, takeOffIdx, absIdxs);
                    if (flightTime > Dronerange) continue;

                    // 枚举落点
                    int farthest = Collections.max(absIdxs);
                    for (int landingIdx = farthest + 1;
                         landingIdx < truckRoute.size(); landingIdx++) {

                        double dronetime = computedronetime(
                                truckRoute, takeOffIdx, absIdxs, landingIdx);
                        // 即使 saving 为负，也记录，以保证无人机使用
                        if (dronetime < bestdronetime) {
                            bestdronetime    = dronetime;
                            bestTO        = takeOffIdx;
                            bestLD        = landingIdx;
                            bestDeliveries = new ArrayList<>(absIdxs);
                        }
                    }
                }
            }

            // 如果没有任何可行的无人机投递方案，则结束
            if (bestTO < 0) break;

            int toNode = truckRoute.get(bestTO);
            List<Integer> deliveryNodes = new ArrayList<>();
            for (int idx : bestDeliveries) {
                deliveryNodes.add(truckRoute.get(idx));
            }
            int ldNode = truckRoute.get(bestLD);

            droneTasks.add(
                    new DroneDeliveryRepresentation(toNode, deliveryNodes, ldNode)
            );

            // 从卡车路径删除被无人机服务的节点
            bestDeliveries.sort(Comparator.reverseOrder());
            for (int idx : bestDeliveries) truckRoute.remove(idx);
            // 更新上一次的无人机落点索引
            lastDroneLandingIdx = truckRoute.indexOf(ldNode);
        }

        SolutionRepresentation newRep = new SolutionRepresentation(truckRoute, droneTasks,centerID);
        return new Solution(newRep, objectiveFunction.calculateObjectiveFunction(newRep));
    }

    private List<List<Integer>> generateSubsets(int maxSize) {
        List<List<Integer>> result = new ArrayList<>();
        backtrack(maxSize, 0, new ArrayList<>(), result);
        return result;
    }

    private void backtrack(int maxSize, int start,
                           List<Integer> curr, List<List<Integer>> res) {
        if (!curr.isEmpty()) {
            res.add(new ArrayList<>(curr));
        }
        if (curr.size() == maxSize) return;
        for (int i = start; i < maxSize; i++) {
            curr.add(i);
            backtrack(maxSize, i + 1, curr, res);
            curr.remove(curr.size() - 1);
        }
    }

    /**
     * 计算载重总和（根据节点进行）
     */
    private double computePayloadWeight(List<Integer> truck, List<Integer> deliveryIdxs) {
        double total = 0;
        for (int idx : deliveryIdxs) {
            int nodeId = truck.get(idx);
            total += instance.getdemand(nodeId);
        }
        return total;
    }

    /**
     * 计算无人机从起飞到最后投放点再返回的飞行时间（直线距离）
     */
    private double computeDroneFlightTime(List<Integer> truck, int toIdx, List<Integer> deliveryIdxs) {
        double droneTime = 0;
        int prevNode = truck.get(toIdx);
        for (int dIdx : deliveryIdxs) {
            int curr = truck.get(dIdx);
            droneTime += objectiveFunction.getdronetime(prevNode, curr);
            prevNode = curr;
        }
        return droneTime;
    }

    private double computedronetime(List<Integer> truck, int toIdx, List<Integer> deliveryIdxs, int ldIdx) {
        double truckTime = 0;
        int prevIdx = toIdx;
        for (int dIdx : deliveryIdxs) {
            truckTime += objectiveFunction.gettrucktime(truck.get(prevIdx), truck.get(dIdx));
            prevIdx = dIdx;
        }
        truckTime += objectiveFunction.gettrucktime(truck.get(prevIdx), truck.get(ldIdx));

        double droneTime = 0;
        int prevNode = truck.get(toIdx);
        for (int dIdx : deliveryIdxs) {
            int dNode = truck.get(dIdx);
            droneTime += objectiveFunction.getdronetime(prevNode, dNode);
            prevNode = dNode;
        }
        droneTime += objectiveFunction.getdronetime(prevNode, truck.get(ldIdx));

        return droneTime;
    }
}



