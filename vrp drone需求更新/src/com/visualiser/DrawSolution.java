
package com.visualiser;

import com.solutioninstance.Coordinate;
import com.solutioninstance.DroneDeliveryRepresentation;
import com.solutioninstance.Solution;
import com.solutioninstance.SolutionInstance;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;


/**
 * JPanel for visualizing one or more Solutions with manual scaling and origin at bottom-left.
 * Draws start node (green), truck route (blue solid), and drone flights (red dashed).
 * Node coordinates are scaled and offset to fill an 800×800 window, with logical (0,0) at panel's bottom-left.
 */

public class DrawSolution extends JPanel {
    private final Map<Integer,Solution> solutions;
    private final SolutionInstance instance;
    private static final int NODE_DIAMETER = 8;            // node size
    private static final Stroke DASHED_STROKE = new BasicStroke(
            1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0,
            new float[]{5, 5}, 0
    );
    private static final Stroke SOLID_STROKE = new BasicStroke(1);

    // manual scaling factors (tweak to zoom in/out)
    private static final double SCALE = 5.0;
    private static final int OFFSET_X = 50;
    private static final int OFFSET_Y = 50;

    public DrawSolution(Map<Integer,Solution> solutions, SolutionInstance instance) {
        this.solutions = solutions;
        this.instance = instance;
        setPreferredSize(new Dimension(800, 800));
        setBackground(Color.LIGHT_GRAY);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(SOLID_STROKE);
        for (Map.Entry<Integer,Solution> entry : solutions.entrySet()) {
            Integer key = entry.getKey();
            Solution sol = entry.getValue();
            Coordinate start = instance.getcenter(key);
            int startX = mapX((int) start.getX());
            int startY = mapY((int) start.getY());
            Coordinate end =instance.getcenter(-1);
            int endX = mapX((int) end.getX());
            int endY = mapY((int) end.getY());


            // Draw start node
            g2.setColor(Color.GREEN);
            drawNode(g2, startX, startY);

            // Draw truck route
            g2.setColor(Color.BLUE);
            drawTruckRoute(g2, startX, startY, sol.getRepresentation().getTruckRep(),endX,endY);

            // Draw drone routes
            List<DroneDeliveryRepresentation> drones = sol.getRepresentation().getDroneRep();
            if (drones != null && !drones.isEmpty()) {
                g2.setColor(Color.RED);
                g2.setStroke(DASHED_STROKE);
                for (DroneDeliveryRepresentation dr : drones) {
                    drawDroneRoute(g2, dr, startX, startY);
                }
                g2.setStroke(SOLID_STROKE);
            }
        }

        g2.dispose();
    }

    // map logical x to panel x (origin-left)
    private int mapX(int x) {
        return OFFSET_X + (int) (x * SCALE);
    }

    // map logical y to panel y (origin-bottom)
    private int mapY(int y) {
        // flip y-axis: panel y = (panelHeight - OFFSET_Y) - y*SCALE
        int panelHeight = getHeight();
        return panelHeight - OFFSET_Y - (int) (y * SCALE);
    }

    private void drawNode(Graphics2D g2, int x, int y) {
        int dx = x - NODE_DIAMETER / 2;
        int dy = y - NODE_DIAMETER / 2;
        g2.fillOval(dx, dy, NODE_DIAMETER, NODE_DIAMETER);
    }

    private void drawTruckRoute(Graphics2D g2, int startX, int startY, List<Integer> truck,int endX,int endY) {
        int prevX = startX, prevY = startY;
        for (int idx : truck) {
            Coordinate coord = instance.getNodeForDelivery(idx);
            int curX = mapX((int) coord.getX());
            int curY = mapY((int) coord.getY());
            g2.drawLine(prevX, prevY, curX, curY);
            drawNode(g2, curX, curY);
            prevX = curX;
            prevY = curY;
        }
        // return to start
        g2.drawLine(prevX, prevY, endX, endY);
    }

    private void drawDroneRoute(Graphics2D g2, DroneDeliveryRepresentation dr, int startX, int startY) {
        int takeX, takeY;
        if (dr.getTakeOffNode() < 0) {
            takeX = startX;
            takeY = startY;
        } else {
            Coordinate to = instance.getNodeForDelivery(dr.getTakeOffNode());
            takeX = mapX((int) to.getX());
            takeY = mapY((int) to.getY());
        }
        int landX, landY;
        if (dr.getLandingNode() < 0) {
            landX = startX;
            landY = startY;
        } else {
            Coordinate la = instance.getNodeForDelivery(dr.getLandingNode());
            landX = mapX((int) la.getX());
            landY = mapY((int) la.getY());
        }

        drawNode(g2, takeX, takeY);
        int prevX = takeX, prevY = takeY;
        for (int idx : dr.getDeliveryNodes()) {
            Coordinate cur = instance.getNodeForDelivery(idx);
            int curX = mapX((int) cur.getX());
            int curY = mapY((int) cur.getY());
            g2.drawLine(prevX, prevY, curX, curY);
            drawNode(g2, curX, curY);
            prevX = curX;
            prevY = curY;
        }
        g2.drawLine(prevX, prevY, landX, landY);
        drawNode(g2, landX, landY);
    }
}

