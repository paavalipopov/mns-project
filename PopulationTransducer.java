package FinalProject2025.PPopov;

import simView.*;

import genDevs.modeling.*;
import GenCol.*;
import java.io.*;
import java.util.*;

public class PopulationTransducer extends ViewableAtomic {
    
    protected double observationInterval;
    protected List<PopulationRecord> dataLog;
    protected GlobalRef globalRef;
    protected double currentTime;
    
    public class PopulationRecord {
        public double time;
        public int sheepCount;
        public int snakeCount;
        public int grassCount;
        public int blankCount;
        
        public PopulationRecord(double t, int sheep, int snake, int grass, int blank) {
            this.time = t;
            this.sheepCount = sheep;
            this.snakeCount = snake;
            this.grassCount = grass;
            this.blankCount = blank;
        }
        
        @Override
        public String toString() {
            return String.format("%.2f,%d,%d,%d,%d", 
                time, sheepCount, snakeCount, grassCount, blankCount);
        }
    }
    
    public PopulationTransducer(double interval) {
        super("PopulationTransducer");
        this.observationInterval = interval;
        this.dataLog = new ArrayList<>();
        this.globalRef = GlobalRef.getInstance();
        this.currentTime = 0.0;
        
        addInport("in");
        addOutport("out");
    }
    
    public void initialize() {
        super.initialize();
        currentTime = 0.0;
        holdIn("observe", observationInterval);
    }
    
    public void deltext(double e, message x) {
        currentTime += e;
        Continue(e);
    }
    
    public void deltint() {
        currentTime += sigma;
        // Count current populations from GlobalRef.state
        int sheepCount = 0;
        int snakeCount = 0;
        int grassCount = 0;
        int blankCount = 0;
        
        for (int i = 0; i < globalRef.state.length; i++) {
            for (int j = 0; j < globalRef.state[i].length; j++) {
                String state = globalRef.state[i][j];
                if ("sheep".equals(state)) {
                    sheepCount++;
                } else if ("snake".equals(state)) {
                    snakeCount++;
                } else if ("grass".equals(state)) {
                    grassCount++;
                } else if ("blank".equals(state)) {
                    blankCount++;
                }
            }
        }
        
        // Record data
        PopulationRecord record = new PopulationRecord(
            currentTime + sigma, sheepCount, snakeCount, grassCount, blankCount
        );
        dataLog.add(record);
        
        // Continue observing
        holdIn("observe", observationInterval);
    }
    
    public void deltcon(double e, message x) {
        deltint();
    }
    
    public message out() {
        message m = new message();
        return m;
    }
    
    public void writeToCSV(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("Time,Sheep,Snake,Grass,Blank");
            for (PopulationRecord record : dataLog) {
                writer.println(record.toString());
            }
            System.out.println("Data written to " + filename);
        } catch (IOException e) {
            System.err.println("Error writing to file: " + e.getMessage());
        }
    }
    
    public void printSummary() {
        System.out.println("\n=== Population Summary ===");
        System.out.println("Total observations: " + dataLog.size());
        if (!dataLog.isEmpty()) {
            PopulationRecord last = dataLog.get(dataLog.size() - 1);
            System.out.println("Final populations at t=" + last.time);
            System.out.println("  Sheep: " + last.sheepCount);
            System.out.println("  Snake: " + last.snakeCount);
            System.out.println("  Grass: " + last.grassCount);
            System.out.println("  Blank: " + last.blankCount);
        }
    }
    
    public List<PopulationRecord> getData() {
        return dataLog;
    }
}