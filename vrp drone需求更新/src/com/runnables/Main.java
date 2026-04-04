package com.runnables;


import com.solutionrunner.Runner;

import java.io.IOException;
import java.util.Random;

//This class is used to produce a solution to a single problem instance
public class Main {

    public static void main(String[] args) throws IOException {

        //Produce a random seed (for repetition if needed)
        int seed = new Random().nextInt(100000);

        //Problem instance file that will be worked on

        //Instantiate new runner using the random seed and the chosen problem instance file
        Runner runner = new Runner(seed);
        runner.loadInstance();
        runner.run();

        System.out.println("Seed = " + seed);

        //Display the solution on screen
        runner.displaySolution();

    }
}
