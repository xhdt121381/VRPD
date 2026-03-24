package com.visualiser;

import com.solutioninstance.Solution;
import com.solutioninstance.SolutionInstance;

import javax.swing.*;

public class SolutionWindow extends JFrame {

    public SolutionWindow(Solution sol[], SolutionInstance instance) {
        initUI();
        DrawSolution panel = new DrawSolution(sol, instance);
        this.add(panel);
        this.setResizable(false);
    }

    //Create UI window
    private void initUI() {
        setTitle("Solution Visual: " + "雅安市受灾需求点配送路径");
        setSize(1200, 1200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
}
