package com.solutioninstance;

// X,Y coordinate to identify location of delivery nodes on coordinate grid
public class Coordinate {

    private final double xCoord, yCoord;

    public Coordinate(double xCoord, double yCoord) {
        this.xCoord = xCoord;
        this.yCoord = yCoord;
    }

    public double getX() {
        return this.xCoord;
    }

    public double getY() {
        return this.yCoord;
    }

    //Retrieve string of coordinate in format (x,y)
    public String toString() {
        String output = "(";
        output += this.getX();
        output += ", ";
        output += this.getY();
        output += ")";

        return output;
    }


}
