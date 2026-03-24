package com.solutioninstance;

import java.util.Random;

//Keeps track of the delivery locations as well as the starting location
public class SolutionInstance {

    //Values to keep track of
    private final Coordinate[] deliveryNodes;
    private final Coordinate startNode;
    private final double[] demand;
    private final double[] duetime;
    private final int numberOfLocations;
    private final Random random;
    private final double[][] distanceMatrix;


    public SolutionInstance(Coordinate[] deliveryNodes, Coordinate start, double[] demand,double[] duetime,Random random,double[][] distanceMatrix) {
        this.deliveryNodes = deliveryNodes;
        this.startNode = start;
        this.numberOfLocations = deliveryNodes.length;
        this.demand = demand;
        this.duetime= duetime;
        this.random = random;
        this.distanceMatrix=distanceMatrix;
    }

    public Coordinate getStartNode() {
        return this.startNode;
    }
    public int getNumberOfLocations() {
        return this.numberOfLocations;
    }
    public Coordinate getNodeForDelivery(int index) {
        return deliveryNodes[index];
    }
    public double getdemand(int index) {
        return demand[index];
    }
    public double getduetime(int index) {
        return duetime[index];
    }
    public double getdistanceMatrix(int index1,int index2) {return distanceMatrix[index1][index2];}

}
