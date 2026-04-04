package com;

import java.util.HashMap;
import java.util.Map;

public class Constants {

    //truck-drone pair number
    public static int K = 7;
    //drone

    public static double Dronerange = 50;
    public static double Dronemaxload = 50;
    public static double dronespeed = (double) 35 /60;

    //truck

    public static double Truckmaxload = 4805;
    public static double truckspeed = (double) 50 /60;



    //node number
    public static int custnum = 41;
    public static int centernum = 7;

    public static int DRONE_CAPACITY = 3;

    public static double penaltyrate = 0;
    //Time Elapsed (5 minutes)
//    public static long RUN_TIME = 300 * 1000;

    public static int ITER = 1 ;
    public static Map<Integer, Double> starttime = Map.of(
            43, 305.3408,
            8, 279.682,
            36, 261.2601207,
            37,323.6267676,
            65,256.4297845,
            26,422.7351393,
            -1,280.00
    );;







}
