package com.heuristics.drr_variations;

import com.Constants;
import com.heuristics.drone.DroneGreedyInsertion;
import com.solutioninstance.*;
import com.solutioninstance.ObjectiveFunction;

import java.util.*;

import static com.Constants.*;

/**
 * Destroy-Repair heuristic with exact drone assignment (DRR_DA)
 */
public class DestroyRepairWithDroneAssignment {
    private final Random random;
    private final ObjectiveFunction objFunc;
    private final SolutionInstance instance;

    public DestroyRepairWithDroneAssignment(Random random, SolutionInstance instance, ObjectiveFunction objFunc) {
        this.random = random;
        this.instance = instance;
        this.objFunc = objFunc;
    }

    /**
     * Apply heuristic to all truck-drone solutions
     */
    public Map<Integer,Solution> applyHeuristic(Map<Integer,Solution> solutions) {
        for (Map.Entry<Integer, Solution> entry : solutions.entrySet()) {
            Integer key = entry.getKey();
            Solution value = entry.getValue();
            solutions.put(key,improve(key,value));
        }
        return solutions;

    }

    /**
     * Improve a single truck-drone route via destroy-repair
     */
    private Solution improve(int centerID,Solution sol) {
        SolutionRepresentation bestRep = sol.getRepresentation();
        double bestCost = sol.getObjectiveFunctionValue();

        int iteration = 0 ;
        int falsecount = 0;
        boolean[] status = { true };

        while (iteration<ITER) {
       /* for (int i=0;i<10;i++){*/
            // deep copy for perturbation
            System.out.println("besttruck:"+ bestRep.getTruckRep());
            System.out.println("bestdrone"+ bestRep.getDroneRep());
            System.out.println("iteration: " + iteration);
            status[0] =true;

            SolutionRepresentation temp = bestRep.deepCopy();
            // —— 在 improve(...) 开头 ——

            // 1. Destroy a random segment from truck route
            List<Integer> removed = destroySegment(temp.getTruckRep());

            // 2. Extract and separate drone tasks within removed segment
            List<Integer> droneNodes = extractDroneNodes(removed, temp.getDroneRep());
            List<Integer> remainingDroneNodes = new ArrayList<>(droneNodes);

            // 3. Repair truck route by greedy reinsertion
            greedyReinsert(centerID,temp.getTruckRep(), removed);
            if (!droneNodes.isEmpty())
            {
                ArrayList<DroneDeliveryRepresentation> newDrones = assignDrones(temp.getTruckRep(), droneNodes,status,temp,falsecount,remainingDroneNodes);
                temp.setDroneRep(newDrones);
            }
            // 4. Assign drones to slots via Hungarian assignment
            if (falsecount>50)
            {
                greedyReinsert(centerID,temp.getTruckRep(), remainingDroneNodes);
                status[0]=true;
            }
            if(status[0]==false)
            {
                falsecount++;
                continue;
            }
            else
            {
                falsecount = 0;
            }
            addpossibledronenode(temp);
            System.out.println("truck:"+ temp.getTruckRep());
            System.out.println("drone"+ temp.getDroneRep());
            double cost = objFunc.calculateObjectiveFunction(temp);
            if (cost < bestCost) {
                bestCost = cost;
                bestRep = temp.deepCopy();

            }
            iteration =iteration+1;
        }


        return new Solution(bestRep, bestCost);
    }

    /**
     * Remove a random contiguous segment from route and return removed nodes
     */
    private List<Integer> destroySegment(List<Integer> truckRoute) {
        int n = truckRoute.size();
        if (n <= 1) return Collections.emptyList();

        int i = random.nextInt(n);
        int j = random.nextInt(n);
        int start = Math.min(i, j);
        int end = Math.max(i, j);

        List<Integer> removed = new ArrayList<>();
        for (int k = end; k >= start; k--) {
            removed.add(truckRoute.remove(k));
        }
        return removed;
    }

    /**
     * Extract any drone-delivery nodes associated with removed truck nodes
     */
    private List<Integer> extractDroneNodes(List<Integer> removed, List<DroneDeliveryRepresentation> droneReps)
    {

        List<Integer> droneNodes = new ArrayList<>();
        Iterator<DroneDeliveryRepresentation> it = droneReps.iterator();
        while (it.hasNext()) {
            DroneDeliveryRepresentation dr = it.next();
            System.out.println(dr);
            if (removed.contains(dr.getTakeOffNode()) || removed.contains(dr.getLandingNode())) {
                droneNodes.addAll(dr.getDeliveryNodes());
                it.remove();
            }
        }



        return droneNodes;
    }


    /**
     * Greedily reinsert truck-only nodes minimizing cost increase
     */
    private void greedyReinsert(int centerID,ArrayList<Integer> route, List<Integer> toInsert) {
        ArrayList<DroneDeliveryRepresentation> emptydrone = new ArrayList<>();
        for (int node : toInsert) {
            double bestDelta = Double.POSITIVE_INFINITY;
            int bestPos = 0;
            for (int pos = 0; pos <= route.size(); pos++) {
                route.add(pos, node);
                double cost = objFunc.calculateObjectiveFunction(new SolutionRepresentation(route, emptydrone,centerID));
                double delta = cost;
                if (delta < bestDelta) {
                    bestDelta = delta;
                    bestPos = pos;
                }
                route.remove(pos);
            }
            route.add(bestPos, node);
        }
    }
    private ArrayList<DroneDeliveryRepresentation> assignDrones(List<Integer> route, List<Integer> droneNodes,boolean[] status,SolutionRepresentation temp,int falsecount,List<Integer> remainingDroneNodes) {
        ArrayList<DroneDeliveryRepresentation> dronerep = new ArrayList<>();
        // 复制一份待配送节点列表，便于在规划中移除已服务的节点
        // 当前可用的卡车起飞点在 route 中的下标

        ArrayList<List<Integer>> truckroute = new ArrayList<>();
        int[] startindex =new int[temp.getDroneRep().size()+1];
        int[] endindex =new int[temp.getDroneRep().size()+1];
        int i=0;
        startindex[0]=0;
        endindex[temp.getDroneRep().size()]=route.size();
        for(DroneDeliveryRepresentation dr : temp.getDroneRep())
        {
            startindex[i+1]=route.indexOf(dr.getLandingNode());
            endindex[i]=route.indexOf(dr.getTakeOffNode())+1;
            i++;
        }
        Arrays.sort(startindex);
        Arrays.sort(endindex);

        for(i=0;i<temp.getDroneRep().size()+1;i++)
        {
            truckroute.add(new ArrayList<>(route.subList(startindex[i],endindex[i])));
        }

        for (List<Integer> singleroute : truckroute)
        {
            int truckIndex = 0;
            int nTruck = singleroute.size();
            while(truckIndex < nTruck && !remainingDroneNodes.isEmpty()){
                // 当前卡车节点作为无人机起飞点
                int launchPoint = singleroute.get(truckIndex);
                DroneDeliveryRepresentation sortie = new DroneDeliveryRepresentation(-1,new ArrayList<Integer>(),-1);
                sortie.setTakeOffNode(launchPoint);

                double flightTime = 0;       // 截止当前，已累计的无人机飞行时间（不含降落段）
                int currentDronePos = launchPoint;  // 当前无人机所在节点（起飞后依次更新）
                double currentLoad = 0;
                int nodesAdded = 0;          // 本趟 sortie 中已添加的无人机配送节点数量
                ArrayList<Integer> nodeserve = new ArrayList<>();

                // 尝试添加最多三个配送节点（贪心选择：从 remainingDroneNodes 中选取最靠近当前的位置）
                while(nodesAdded < DRONE_CAPACITY && !remainingDroneNodes.isEmpty()){
                    double bestExtra = Double.MAX_VALUE;
                    int bestDrone = -1;
                    double bestWeight = 0;


                    // 找到从 currentDronePos 出发，增加飞行时间最少的无人机配送节点
                    for (int d : remainingDroneNodes) {
                        double weightD = instance.getdemand(d);
                        // 修改：如果该节点重量与当前已挂载重量之和超出 50kg，则跳过
                        if (currentLoad + weightD > 50.0) {
                            continue;
                        }
                        double extra = objFunc.getdronetime(currentDronePos, d);
                        if (extra < bestExtra) {
                            bestExtra = extra;
                            bestDrone = d;
                            bestWeight = weightD;
                        }
                    }

                    // 判断加入该无人机配送节点后，是否存在可行的降落点
                    // 降落点必须在当前卡车路径中 launchPoint 之后，并使得总飞行时间（加入该节点 + 降落段）不超过 50 分钟
                    boolean feasible = false;
                    for (int j = truckIndex + 1; j < nTruck; j++){
                        int landingCandidate = singleroute.get(j);
                        double candidateTotal = flightTime +objFunc.getdronetime(currentDronePos, bestDrone)
                                + objFunc.getdronetime(bestDrone, landingCandidate);
                        if (candidateTotal <= 50 ){
                            feasible = true;
                        }
                    }

                    // 如果加入该节点后还存在可行降落点，则选择它
                    if (feasible){
                        nodeserve.add(bestDrone);                      // 添加无人机配送节点
                        remainingDroneNodes.remove((Integer) bestDrone); // 从待服务列表中移除
                        flightTime += objFunc.getdronetime(currentDronePos, bestDrone); // 更新累计飞行时间（不含降落段）
                        currentDronePos = bestDrone;                // 更新无人机当前位置
                        currentLoad += bestWeight;
                        nodesAdded++;
                    } else {
                        // 无法在约束下再加更多配送节点，结束添加
                        break;
                    }
                }

                // 选择降落点：在卡车路径中选一个后续节点使得整个无人机 sortie（含降落段）满足约束且飞行时间最小
                int chosenLandingIndex = -1;
                double minLandingTotal = Double.MAX_VALUE;
                for (int j = truckIndex + 1; j < nTruck; j++) {
                    int landingPoint = singleroute.get(j);
                    double totalCandidate = flightTime + objFunc.getdronetime(currentDronePos, landingPoint);
                    if (totalCandidate <= 50 && totalCandidate < minLandingTotal) {
                        minLandingTotal = totalCandidate;
                        chosenLandingIndex = j;
                    }
                }

                // 如果无法找到合适降落点，则无法规划更多 sortie，退出循环
                if ((chosenLandingIndex == -1)||nodeserve.isEmpty()) {
                    truckIndex++;
                    continue;
                }
                sortie.setDeliveryNodes(nodeserve);
                int landingPoint = singleroute.get(chosenLandingIndex);
                sortie.setlandingNode(landingPoint);
                dronerep.add(sortie);

                // 更新 truckIndex 为本趟 sortie 的降落点下标，确保后续 sortie 不跨越已用的卡车节点区间
                truckIndex = chosenLandingIndex;
            }
        }

        // 当卡车路径还有剩余节点且还有无人机节点待服务时

        if(!remainingDroneNodes.isEmpty())
        {
            status[0] = false;
        }
        return dronerep;

    }

    private void addpossibledronenode (SolutionRepresentation rep)
    {
        ArrayList<DroneDeliveryRepresentation> dronerep = new ArrayList<>();
        ArrayList<List<Integer>> truckroute = new ArrayList<>();
        ArrayList<Integer> truckroutetodelete = new ArrayList<>();
        int[] startindex =new int[rep.getDroneRep().size()+1];
        int[] endindex =new int[rep.getDroneRep().size()+1];
        boolean valid[] = new boolean[rep.getTruckRep().size()];
        for (int i=0;i<rep.getTruckRep().size();i++)
        {
            valid[i]=true;
        }
        int i=0;
        startindex[0]=0;
        endindex[rep.getDroneRep().size()]=rep.getTruckRep().size()-1;
        for(DroneDeliveryRepresentation dr : rep.getDroneRep())
        {
            int takeoffindex =rep.getTruckRep().indexOf(dr.getTakeOffNode());
            int landingindex =rep.getTruckRep().indexOf(dr.getLandingNode());
            valid[takeoffindex] = false;
            valid[landingindex] = false;
            startindex[i+1]=rep.getTruckRep().indexOf(dr.getLandingNode());
            endindex[i]=rep.getTruckRep().indexOf(dr.getTakeOffNode());
            i++;

        }
        Arrays.sort(startindex);
        Arrays.sort(endindex);

        System.out.println("valid:"+ Arrays.toString(valid));
        for(i=0;i<rep.getDroneRep().size()+1;i++)
        {
            truckroute.add(new ArrayList<>(rep.getTruckRep().subList(startindex[i],endindex[i]+1)));
        }

        for (List<Integer> singleroute : truckroute)
        {
            int validtakeoffNode=-1;
            int validlandingNode=-1;
            boolean feasible =false;
            ArrayList<Integer> deliveryNode = new ArrayList<>();
            for (int idx = 0; idx < rep.getTruckRep().size(); idx++)
            {
                if (feasible) break;
                if (!valid[idx]) continue;
                if (idx == 0 || idx == rep.getTruckRep().size() - 1) continue;
                int custNode = rep.getTruckRep().get(idx);
                double demandKg = instance.getdemand(custNode);
                if (demandKg > Dronemaxload)  continue;

                for (int takeoffIndex=0;takeoffIndex<singleroute.size()-1;takeoffIndex++)
                {
                    if (feasible) break;
                    if (singleroute.get(takeoffIndex)==custNode) continue;
                    for (int landingIndex=takeoffIndex+1;landingIndex<singleroute.size();landingIndex++)
                    {
                        int takeoffNode = singleroute.get(takeoffIndex);
                        int landingNode = singleroute.get(landingIndex);
                        if (landingNode==custNode) continue;
                        if (truckroutetodelete.contains(landingNode)) continue;
                        if (truckroutetodelete.contains(takeoffNode)) continue;
                        double timeTakeoffToCust = objFunc.getdronetime(takeoffNode, custNode);
                        double timeCustToLanding = objFunc.getdronetime(custNode, landingNode);
                        if (timeTakeoffToCust + timeCustToLanding < Dronerange) {
                            validtakeoffNode=takeoffNode;
                            deliveryNode.add(custNode);
                            validlandingNode=landingNode;
                            feasible = true;
                            valid[rep.getTruckRep().indexOf(landingNode)] = false;
                            valid[idx] = false;
                            valid[rep.getTruckRep().indexOf(takeoffNode)]= false;
                            truckroutetodelete.add(Integer.valueOf(custNode));
                            break;
                        }
                    }

                }
            }
            if(feasible){
                DroneDeliveryRepresentation newDrone = new DroneDeliveryRepresentation(validtakeoffNode,deliveryNode,validlandingNode);
                dronerep.add(newDrone);

            }

        }
        rep.getTruckRep().removeAll(truckroutetodelete);
        rep.setDroneRep(dronerep);

    }
}



