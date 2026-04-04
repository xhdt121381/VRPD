package com.solutionrunner;

import com.heuristics.KMeansClustering;
import com.heuristics.drr_variations.DestroyRepairWithDroneAssignment;
import com.solutioninstance.*;
import com.visualiser.SolutionWindow;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;

import static com.Constants.*;

public class Runner {

    private Random random;
    private SolutionInstance instance;
    private Solution solution[];
    private ObjectiveFunction objectiveFunction;



    public Runner(int seed) {
        this.random = new Random(seed);
    }

    public void loadInstance()  {

        this.instance = loadSolutionInstance();

        //Initialise the objective function
        objectiveFunction = new ObjectiveFunction(this.instance);


    }


    public static SolutionInstance loadSolutionInstance()  {
        Coordinate[] deliveryNodes = new Coordinate[N];
        double[] demand = new double[N];
        double[] duetime = new double[N];
        double[][] distanceMatrix = new double[N+1][N+1];
        Coordinate start = new Coordinate(89.18565, 113.41860);
        try{
            String excelPath = "雅安市受灾点信息.xlsx";
            FileInputStream fis = new FileInputStream(excelPath);
            Workbook workbook = new XSSFWorkbook(fis);
            Sheet sheet = workbook.getSheetAt(0);
            int firstDataRowIndex = 1;
            int lastRowIndex = N;
            // 5. 逐行读取
            for (int i = firstDataRowIndex; i <= lastRowIndex; i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    // 如果整个行为空，跳过
                    continue;
                }

                Cell cellX = row.getCell(3);
                Cell cellY = row.getCell(4);
                Cell cellD = row.getCell(7);
                Cell cellTW = row.getCell(8);

                double xVal = cellX.getNumericCellValue();
                double yVal = cellY.getNumericCellValue();
                double dVal = cellD.getNumericCellValue();
                double twVal = cellTW.getNumericCellValue();

                int idx = i - firstDataRowIndex; // 数组下标从 0 开始
                deliveryNodes[idx] = new Coordinate(xVal,yVal);
                demand[idx] =  dVal;
                duetime[idx] = twVal;
            }

            workbook.close();

            fis.close();
        } catch (
                FileNotFoundException e) {
            // Excel 文件不存在，把异常记录下来，返回一个默认值。你也可以抛一个自定义 RuntimeException
            System.err.println("Excel 文件找不到" );


        } catch (IOException e) {
            // 解析 Excel 时出错，也返回一个默认值
            System.err.println("读取/解析 Excel 时出错: " + e.getMessage());


        }
        try {
            FileInputStream fis = new FileInputStream("雅安市驾车距离矩阵.xlsx");
            Workbook workbook = new XSSFWorkbook(fis);
            // 假设我们需要的矩阵在第一个 Sheet
            Sheet sheet = workbook.getSheetAt(0);
            // 首先读取第一行，确定有多少个节点。我们约定：第一行的列数 - 1 = 节点数量


            // 从第 1 行（rowIndex=1）到第 numNodes 行（rowIndex=numNodes），对应节点 0~(numNodes-1)
            for (int i = 1; i <= N+1; i++) {
                Row row = sheet.getRow(i);
                // 从第 1 列（colIndex=1）到第 numNodes 列（colIndex=numNodes）
                for (int j = 1; j <= N+1; j++) {
                    Cell cell = row.getCell(j);
                    double distance = 0;
                    if (cell != null && cell.getCellType() == CellType.NUMERIC) {
                        distance = cell.getNumericCellValue();
                    } else if (cell != null && cell.getCellType() == CellType.STRING) {
                        // 有时候单元格里“99999999”会被当成字符串读入，可尝试转 double
                        try {
                            distance = Double.parseDouble(cell.getStringCellValue());
                        } catch (NumberFormatException e) {
                            distance = Double.POSITIVE_INFINITY;
                        }
                    } else {
                        // 空单元格或其它类型
                        distance = Double.POSITIVE_INFINITY;
                    }
                    // 把值放到 [i-1][j-1]
                    distanceMatrix[i - 1][j - 1] = distance/1000;
                }
            }

            workbook.close();
            fis.close();
        } catch (FileNotFoundException e) {
            // Excel 文件不存在，把异常记录下来，返回一个默认值。你也可以抛一个自定义 RuntimeException
            System.err.println("Excel 文件找不到" );

        } catch (IOException e) {
            // 解析 Excel 时出错，也返回一个默认值
            System.err.println("读取/解析 Excel 时出错: " + e.getMessage());
        }
            return new SolutionInstance(deliveryNodes, start, demand, duetime, new Random(42),distanceMatrix);
    }







    public void run() {


        //k-means clustering. produce array of SolutionRepresentation objects. and apply TNN and DGI to all of them for initialisation.

        KMeansClustering KMC = new KMeansClustering(random, objectiveFunction, instance);

        //this.solution = KMC.cluster(k);
        this.solution = KMC.selectClusters(K);
        for (int i = 0; i < this.solution.length; i++) {

            System.out.println("Cluster Truck Representation, Tour " + i);
            for (int j = 0; j < this.solution[i].getRepresentation().getTruckRep().size(); j++) {
                System.out.print(this.solution[i].getRepresentation().getTruckRep().get(j) + ", ");
            }
            System.out.println();

            System.out.println("Cluster Drone Representation, Tour " + i);
            for (int j = 0; j < this.solution[i].getRepresentation().getDroneRep().size(); j++) {
                System.out.print(this.solution[i].getRepresentation().getDroneRep().get(j).toString() + ", ");
            }
            System.out.println();

        }

        for (int i = 0; i < this.solution.length; i++){
            System.out.println("Object Function Cluster " + i + " = " + solution[i].getObjectiveFunctionValue() + " units of time");
        }

        System.out.println("Running...");



       DestroyRepairWithDroneAssignment DRRDA = new DestroyRepairWithDroneAssignment(this.random, this.instance, this.objectiveFunction);

        this.solution = DRRDA.applyHeuristic(this.solution);

    /*    ALNS DRRDA = new ALNS(this.random, this.instance, this.objectiveFunction,2000);

        this.solution = DRRDA.runALNS(this.solution);*/

//
        for (int i = 0; i < this.solution.length; i++) {

            System.out.println("Truck Representation, Tour " + i);
            for (int j = 0; j < this.solution[i].getRepresentation().getTruckRep().size(); j++) {
                System.out.print(this.solution[i].getRepresentation().getTruckRep().get(j) + ", ");
            }
            System.out.println();

            System.out.println("Drone Representation, Tour " + i);
            for (int j = 0; j < this.solution[i].getRepresentation().getDroneRep().size(); j++) {
                System.out.print(this.solution[i].getRepresentation().getDroneRep().get(j).toString() + ", ");
            }
            System.out.println();

        }

        double totalcost = calculatetotalObjectiveFunction(solution);

        for (int i = 0; i < this.solution.length; i++){
            System.out.println("Object Function Cluster " + i + " = " + solution[i].getObjectiveFunctionValue() + " minutes");
        }
        System.out.println("Object Function Value " + " = " + totalcost + " minutes");




    }
    public double calculatetotalObjectiveFunction(Solution[] solution) {

        Map<Integer, Double> completion = new HashMap<>(N);
        for(int i=0;i<solution.length;i++)
        {
            ArrayList<Integer> truckRoute = solution[i].getRepresentation().getTruckRep();
            double truckTime = 0.0;
            int prevNode = -1;
            // go from start → first, first → second, …, last → back to start
            for (int idx = 0; idx < truckRoute.size(); idx++) {
                int curNode = truckRoute.get(idx);
                truckTime += objectiveFunction.gettrucktime(prevNode, curNode);
                completion.put(curNode, truckTime);
                truckTime += 8;
                prevNode = curNode;
            }

            if (solution[i].getRepresentation().getDroneRep()!=null)
            {
                for (DroneDeliveryRepresentation dr : solution[i].getRepresentation().getDroneRep()) {
                    int takeOff = dr.getTakeOffNode();
                    int landing = dr.getLandingNode();
                    List<Integer> drops = dr.getDeliveryNodes();
                    // when can drone actually leave?  after truck arrival + any prior delays
                    double departTime = 0;
                    if (takeOff!=-1)
                    {
                        departTime = completion.get(takeOff)+8;
                    }
                    double droneTime = departTime + 1.5;

                    // fly from takeOff → first drop
                    droneTime += objectiveFunction.getdronetime(takeOff, drops.get(0));
                    completion.put(drops.get(0), droneTime);
                    droneTime += 5;

                    // in‐flight between drops
                    for (int j = 0; j < drops.size() - 1; j++) {
                        int from = drops.get(j), to = drops.get(j + 1);
                        droneTime += objectiveFunction.getdronetime(from, to);
                        completion.put(to, droneTime);
                        droneTime += 5;
                    }

                    // fly back to landing node
                    droneTime += objectiveFunction.getdronetime(drops.get(drops.size() - 1), landing);
                    droneTime += 1.5;
                    // compare with truck arrival at landing + delays'
                    if (landing!=-1)
                    {
                        double truckReadytime = completion.get(landing)+8;
                        if (droneTime > truckReadytime) {
                            int landingIdx = truckRoute.indexOf(landing);
                            if (landingIdx != -1 && landingIdx + 1 < truckRoute.size()) {
                                double timedelay = droneTime- truckReadytime;
                                for (int j = landingIdx+1; j < truckRoute.size(); j++) {
                                    int curNode = truckRoute.get(j);
                                    double oldTime = completion.get(curNode);
                                    completion.put(curNode, oldTime + timedelay);
                                }
                            }
                        }
                    }

                }
            }

            //
            // 3) COMPUTE objective: average completion + weighted tardiness
            //

        }
        System.out.println(completion);
        double sumTime = 0.0, sumPenalty = 0.0;
        for (int custId = 0; custId < N ;custId++) {
            double Ci = completion.getOrDefault(custId, 0.0);
            sumTime += Ci;
            double twEnd = instance.getduetime(custId);
            if (Ci > twEnd) {
                sumPenalty += penaltyrate * (Ci - twEnd);
            }
            if (!completion.containsKey(custId)) {
                System.err.println("Warning: customer " + custId + " was not served!");
                // return very large value or throw error
            }
        }
        return (sumTime + sumPenalty)/N;
    }


    public void displaySolution() {
        SolutionWindow window = new SolutionWindow(this.solution, this.instance);
        window.setVisible(true);
    }


}
