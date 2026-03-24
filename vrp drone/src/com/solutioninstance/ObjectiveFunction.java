package com.solutioninstance;


import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.FileInputStream;
import java.io.IOException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import static com.Constants.*;


//Used to calculate the total time of deliveries
public class ObjectiveFunction {

    private final SolutionInstance instance;


    public ObjectiveFunction(SolutionInstance instance) {
        this.instance = instance;
    }

    public double calculateObjectiveFunction(SolutionRepresentation rep) {
        int size = rep.getTruckRep().size();
        if (rep.getDroneRep() != null) {
            for (DroneDeliveryRepresentation dr : rep.getDroneRep()) {
                List<Integer> drops = dr.getDeliveryNodes();
                size += drops.size();
            }
        }
        Map<Integer, Double> completion = new HashMap<>(size);
        ArrayList<Integer> truckRoute = rep.getTruckRep();
        double truckTime = 0.0;
        int prevNode = -1;
        // go from start → first, first → second, …, last → back to start
        for (int idx = 0; idx < truckRoute.size(); idx++) {
            int curNode = truckRoute.get(idx);
            truckTime += gettrucktime(prevNode, curNode);
            completion.put(curNode, truckTime);
            truckTime += 8;
            prevNode = curNode;
        }

        if (rep.getDroneRep() != null) {
            for (DroneDeliveryRepresentation dr : rep.getDroneRep()) {
                int takeOff = dr.getTakeOffNode();
                int landing = dr.getLandingNode();
                List<Integer> drops = dr.getDeliveryNodes();
                // when can drone actually leave?  after truck arrival + any prior delays
                double departTime = 0;
                if (takeOff != -1) {
                    departTime = completion.get(takeOff) + 8;
                }
                double droneTime = departTime + 1.5;

                // fly from takeOff → first drop
                droneTime += getdronetime(takeOff, drops.get(0));
                completion.put(drops.get(0), droneTime);
                droneTime += 5;

                // in‐flight between drops
                for (int j = 0; j < drops.size() - 1; j++) {
                    int from = drops.get(j), to = drops.get(j + 1);
                    droneTime += getdronetime(from, to);
                    completion.put(to, droneTime);
                    droneTime += 5;
                }

                // fly back to landing node
                droneTime += getdronetime(drops.get(drops.size() - 1), landing);
                droneTime += 1.5;
                // compare with truck arrival at landing + delays'
                if (landing != -1) {
                    double truckreadytime = completion.get(landing) + 8;
                    if (droneTime > truckreadytime) {

                        int landingIdx = truckRoute.indexOf(landing);
                        if (landingIdx != -1 && landingIdx + 1 < truckRoute.size()) {
                            double timedelay = droneTime - truckreadytime;
                            for (int i = landingIdx + 1; i < truckRoute.size(); i++) {
                                int curNode = truckRoute.get(i);
                                double oldTime = completion.get(curNode);
                                completion.put(curNode, oldTime + timedelay);
                            }
                        }
                    }
                }

            }
        }

        //
        // 3) COMPUTE objective: average completion + weighted tardiness
        //
        double sumTime = 0.0, sumPenalty = 0.0;
        for (int custId : completion.keySet()) {
            double Ci = completion.getOrDefault(custId, 0.0);
            sumTime += Ci;
            double twEnd = instance.getduetime(custId);
            if (Ci > twEnd) {
                sumPenalty += penaltyrate * (Ci - twEnd);
            }
        }
        return (sumTime + sumPenalty) / size;

    }


    //Calculate truck time of two adjacent coordinates
    public double gettrucktime(int startNode, int endNode) {

        return gettruckdistance(startNode, endNode) / truckspeed;
    }

    public double getdronetime(int startNode, int endNode) {
        return getdronedistance(startNode, endNode) / dronespeed;

    }

    //Euclidean distance
    public double getdronedistance(int startNode, int endNode) {
        if (startNode != -1 && endNode != -1) {
            Coordinate startNodeCo = instance.getNodeForDelivery(startNode);
            Coordinate endNodeCo = instance.getNodeForDelivery(endNode);
            double xDistance = Math.abs(startNodeCo.getX() - endNodeCo.getX());
            double yDistance = Math.abs(startNodeCo.getY() - endNodeCo.getY());
            double xSquaredDistance = Math.pow(xDistance, 2);
            double ySquaredDistance = Math.pow(yDistance, 2);
            return Math.pow(xSquaredDistance + ySquaredDistance, 0.5);
        } else if (startNode == -1 && endNode != -1) {
            Coordinate startNodeCo = instance.getStartNode();
            Coordinate endNodeCo = instance.getNodeForDelivery(endNode);
            double xDistance = Math.abs(startNodeCo.getX() - endNodeCo.getX());
            double yDistance = Math.abs(startNodeCo.getY() - endNodeCo.getY());
            double xSquaredDistance = Math.pow(xDistance, 2);
            double ySquaredDistance = Math.pow(yDistance, 2);
            return Math.pow(xSquaredDistance + ySquaredDistance, 0.5);
        } else if (startNode != -1 && endNode == -1) {
            Coordinate startNodeCo = instance.getNodeForDelivery(startNode);
            Coordinate endNodeCo = instance.getStartNode();
            ;
            double xDistance = Math.abs(startNodeCo.getX() - endNodeCo.getX());
            double yDistance = Math.abs(startNodeCo.getY() - endNodeCo.getY());
            double xSquaredDistance = Math.pow(xDistance, 2);
            double ySquaredDistance = Math.pow(yDistance, 2);
            return Math.pow(xSquaredDistance + ySquaredDistance, 0.5);
        } else {
            return 0;
        }

    }

    public double gettruckdistance(int startNode, int endNode) {

            if (startNode != -1 && endNode != -1) {
                return instance.getdistanceMatrix(startNode+1, endNode+1);
            } else if (startNode == -1 && endNode != -1) {
                return instance.getdistanceMatrix(0, endNode+1);
            } else if (startNode != -1 && endNode == -1) {
                return instance.getdistanceMatrix(startNode+1, 0);
            } else {
                return 0;
            }

    }
}
