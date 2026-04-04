package com.solutioninstance;

import java.util.Map;
import java.util.Random;

//Keeps track of the delivery locations as well as the starting location
public class SolutionInstance {

    //Values to keep track of
    private final Map<Integer,Coordinate> deliveryNodes;
    private final Map<Integer,Coordinate> center;
    private final Map<Integer,Double> demand;
    private final Map<Integer,Double> duetime;
    private final Map<Integer, Map<Integer, Double>> distanceMatrix;
    private final Random random;



    public SolutionInstance(Map<Integer,Coordinate> deliveryNodes, Map<Integer,Coordinate> center, Map<Integer,Double> demand, Map<Integer,Double> duetime, Map<Integer, Map<Integer, Double>> distanceMatrix, Random random) {
        this.deliveryNodes = deliveryNodes;
        this.center = center;
        this.demand = demand;
        this.duetime= duetime;
        this.distanceMatrix=distanceMatrix;
        this.random = random;
    }
    public Coordinate getNodeForDelivery(int index) {return this.deliveryNodes.get(index);}
    public Coordinate getcenter(int index) {return this.center.get(index);}
    public double getdemand(int index) {
        return this.demand.get(index);
    }
    public double getduetime(int index) {
        return this.duetime.get(index);
    }
    public double getdistanceMatrix(int index1,int index2) {return this.distanceMatrix.get(index1).get(index2);}
    public Map<Integer,Coordinate> getallcenter() {return this.center;}
    public Map<Integer,Coordinate> getalldeliverynode() {return this.deliveryNodes;}

}
