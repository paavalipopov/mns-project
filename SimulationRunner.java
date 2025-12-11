package FinalProject2025.PPopov;

import genDevs.simulation.*;
import java.io.*;

public class SimulationRunner {
    public static int simIter = 100000;

    public static void runSingleSimulation(
            int xDim, 
            int yDim, 
            int scenario, 
            boolean grassEverywhere,
            long seed,
            String outputFile) {
        
        // Set seed for reproducibility
        GlobalRef.setSeed(seed);
        
        // Create space
        SheepGrassCellSpace space = new SheepGrassCellSpace(xDim, yDim, scenario, grassEverywhere);
        
        // Run simulation
        coordinator r = new coordinator(space);
        r.initialize();
        // r.simulate(simIter);
        r.simulate_TN(1000.0);
        
        // Save results
        space.transducer.writeToCSV(outputFile);
        space.transducer.printSummary();
    }
    
    public static void runParameterExploration() {
        // Vary parameters systematically
        double[] sheepMoveTs = {0.5, 1.0, 1.5};
        double[] snakeMoveTs = {1.0, 1.5, 2.0};
        long[] seeds = {41L, 42L, 43L, 44L, 45L, 123L, 456L, 789L, 1011L};  // Multiple runs per scenario
        
        GlobalRef globalRef = GlobalRef.getInstance();
        
        int configNum = 0;
        for (double sheepMoveT : sheepMoveTs) {
            for (double snakeMoveT : snakeMoveTs) {
                configNum++;

                // Set parameters
                globalRef.sheepMoveT = sheepMoveT;
                globalRef.snakeMoveT = snakeMoveT;
                
                System.out.println("\n========================================");
                System.out.println("Config " + configNum + 
                    ": sheepMoveT=" + sheepMoveT + 
                    ", snakeMoveT=" + snakeMoveT);
                System.out.println("========================================");
                
                
                for (int runNum = 0; runNum < seeds.length; runNum++) {
                    System.out.println("\n========================================");
                    System.out.println("Running " + (runNum + 1));
                    System.out.println("========================================");
                    
                    String filename = String.format(
                        "results_config%d_sheep%.1f_snake%.1f_run%d.csv", 
                        configNum, sheepMoveT, snakeMoveT, runNum + 1);

                    runSingleSimulation(40, 30, 3, true, 42L, filename);
                    }
            }
        }
    }
    
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("explore")) {
            runParameterExploration();
        } else {
            // Default: single run
            runSingleSimulation(40, 30, 3, true, 42L, "results.csv");
        }
    }
}