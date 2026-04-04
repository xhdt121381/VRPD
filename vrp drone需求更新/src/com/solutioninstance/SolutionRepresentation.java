package com.solutioninstance;

import java.util.ArrayList;


//Keeps track of both truck and drone solution list
public class SolutionRepresentation {

    private ArrayList<DroneDeliveryRepresentation> droneRep;
    private ArrayList<Integer> truckRep;
    private int center;

    public SolutionRepresentation(ArrayList<Integer> truckRep, ArrayList<DroneDeliveryRepresentation> droneRep ,int center) {

        setTruckRep(truckRep);
        setDroneRep(droneRep);
        setcenter(center);
    }

    public ArrayList<Integer> getTruckRep() {
        return truckRep;
    }
    public ArrayList<DroneDeliveryRepresentation> getDroneRep() {
        return droneRep;
    }
    public int getCenter() {return center;}
    public void setTruckRep(ArrayList<Integer> newRep) {
        this.truckRep = newRep;
    }
    public void setDroneRep(ArrayList<DroneDeliveryRepresentation> newRep) {
        if (this.droneRep == null) {
            this.droneRep = new ArrayList<>();
        }
        if (newRep != null) {
            this.droneRep.addAll(newRep);
        }
    }
    public void setcenter(int center)
    {
        this.center=center;
    }


    //Copy whole solution representation
    public SolutionRepresentation deepCopy() {
        ArrayList<Integer> truckRepCopy = copyTruckRep();
        ArrayList<DroneDeliveryRepresentation> droneRepCopy = copyDroneDelivery();
        int centerCopy = copycenter();
        return new SolutionRepresentation(truckRepCopy, droneRepCopy,centerCopy);
    }


    //Copy truck solution
    private ArrayList<Integer> copyTruckRep() {
        ArrayList<Integer> copyOfTruck = new ArrayList<>();
        for (int i = 0; i < this.truckRep.size(); i++) {
            copyOfTruck.add(truckRep.get(i));
        }
        return copyOfTruck;
    }

    //Copy drone solution
    private ArrayList<DroneDeliveryRepresentation> copyDroneDelivery() {
        ArrayList<DroneDeliveryRepresentation> copyOfDrone = new ArrayList<>();
        for (int i = 0; i < this.droneRep.size(); i++) {
            DroneDeliveryRepresentation temp = new DroneDeliveryRepresentation(this.droneRep.get(i).getTakeOffNode(), this.droneRep.get(i).getDeliveryNodes(), this.droneRep.get(i).getLandingNode());
            copyOfDrone.add(temp);
        }
        return copyOfDrone;
    }
    private int copycenter(){
        int copyofcenter;
        copyofcenter=this.center;
        return copyofcenter;
    }
}
