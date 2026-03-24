package com.solutioninstance;

import java.util.ArrayList;
import java.util.List;
//Represents one single drone delivery
public class DroneDeliveryRepresentation {

    // 无人机起飞节点
    private int takeOffNode;
    // 无人机的连续配送节点列表
    private ArrayList<Integer> deliveryNodes;
    // 无人机降落节点（可选，如果无人机不要求立即返回则可设置为 -1 或者其他特殊标识）
    private int landingNode;

    /**
     * 构造函数：设定起飞节点、配送节点列表以及降落节点
     * 如果无人机最终需要降落在卡车上，就指定 landingNode；如果不返回也可传入 -1
     */
    public DroneDeliveryRepresentation(int takeOffNode, List<Integer> deliveryNodes, int landingNode) {
        this.takeOffNode = takeOffNode;
        // 使用新的 ArrayList 以确保内部数据独立于传入列表
        this.deliveryNodes = new ArrayList<>(deliveryNodes);
        this.landingNode = landingNode;
    }
    public int getTakeOffNode() {
        return takeOffNode;
    }
    public ArrayList<Integer> getDeliveryNodes() {
        return deliveryNodes;
    }
    public int getLandingNode() {
        return landingNode;
    }

    public void setDroneDeliveryRep(int takeOff, ArrayList<Integer> deliveryNodes, int landing) {
        this.takeOffNode = takeOff;
        this.deliveryNodes = deliveryNodes;
        this.landingNode = landing;
    }
    public void setTakeOffNode(int takeOff) {
        this.takeOffNode = takeOff;
    }
    public void setDeliveryNodes(ArrayList<Integer> deliveryNodes) {
        this.deliveryNodes= deliveryNodes;
    }
    public void setlandingNode(int landingNode) {
        this.landingNode = landingNode;
    }


    @Override
    public String toString() {
        StringBuilder output = new StringBuilder("(");
        output.append("TakeOff: ").append(takeOffNode).append(", ");
        output.append("DeliveryNodes: ").append(deliveryNodes).append(", ");
        output.append("Landing: ").append(landingNode);
        output.append(")");
        return output.toString();
    }
}
