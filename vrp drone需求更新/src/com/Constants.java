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
    public static int custnum = 37;
    public static int centernum = 7;

    public static int DRONE_CAPACITY = 3;

    public static double penaltyrate = 0;
    //Time Elapsed (5 minutes)
//    public static long RUN_TIME = 300 * 1000;

    public static int ITER = 1 ;
    public static Map<Integer, Double> starttime = Map.of(
            56, 384.4708836,
            5, 318.1571361,
            -1, 305.00,
            32,327.6464,
            46,409.156,
            57,368.4566648,
            -2,335.00
    );;







}
