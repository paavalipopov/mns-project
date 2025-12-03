package FinalProject2025.PPopov;

import simView.*;
import genDevs.modeling.*;
import genDevs.simulation.*;
import genDevs.simulation.heapSim.HeapCoord;
import genDevs.simulation.realTime.*;
import genDevs.simulation.special.*;
import GenCol.*;
import genDevs.plots.*;
import java.util.*;
import java.awt.*;
import twoDCellSpace.TwoDimCellSpace;
import twoDCellSpace.TwoDimCell;

import java.text.*;
import java.io.*;

public class SheepGrassCellSpace extends TwoDimCellSpace {
    GlobalRef globalRef = GlobalRef.getInstance();
    newCellGridPlot plot;

    public SheepGrassCellSpace() {
        //
        this(30, 30, 7);
    }

    public SheepGrassCellSpace(int xDim, int yDim, int scenario) {
        super("Grass field Space", xDim, yDim);
        globalRef.setDim(xDim, yDim);
        GlobalRef.setSeed(42L);

        plot = new newCellGridPlot("grassFieldCellSpace", 0.1, "", 400, "", 400);
        plot.setCellSize(5);
        // plot.getCellGridView().displayGrid=true; // the grid is displayed as white
        plot.setCellGridViewLocation(570, 100);

        this.numCells = xDim * yDim;

        for (int i = 0; i < xDimCellspace; i++) {
            for (int j = 0; j < yDimCellspace; j++) {
                worldCell fc = new worldCell(i, j);

                addCell(fc, xDimCellspace, yDimCellspace);
                globalRef.cell_ref[i][j] = fc;
            }
        }

        switch (scenario) {
            case 1:
                // CASE 1
                worldCell c1 = (worldCell) withId(xDimCellspace / 2, xDimCellspace / 2);
                c1.grass = true;
                break;
            case 2:
                // CASE 2
                worldCell c21 = (worldCell) withId(xDimCellspace / 3, xDimCellspace / 3);
                c21.grass = true;
                worldCell c22 = (worldCell) withId(2 * xDimCellspace / 3, xDimCellspace / 3);
                c22.grass = true;
                worldCell c23 = (worldCell) withId(xDimCellspace / 3, 2 * xDimCellspace / 3);
                c23.grass = true;
                break;
            case 3:
                // CASE 3
                worldCell c3 = (worldCell) withId(xDimCellspace / 2 - 1, xDimCellspace / 2);
                c3.sheep = true;
                break;
            case 4:
                // CASE 4
                worldCell c41 = (worldCell) withId(xDimCellspace / 3 - 1, xDimCellspace / 3 - 1);
                c41.sheep = true;
                worldCell c42 = (worldCell) withId(2 * xDimCellspace / 3 - 1, xDimCellspace / 3 - 1);
                c42.sheep = true;
                worldCell c43 = (worldCell) withId(xDimCellspace / 3 - 1, 2 * xDimCellspace / 3 - 1);
                c43.sheep = true;
                break;
            case 5:
                // CASE 5
                worldCell c51 = (worldCell) withId(xDimCellspace / 2 - 1, xDimCellspace / 2 + 2);
                c51.grass = true;
                worldCell c52 = (worldCell) withId(xDimCellspace / 2, xDimCellspace / 2 + 2);
                c52.sheep = true;
                worldCell c53 = (worldCell) withId(xDimCellspace / 2 + 1, xDimCellspace / 2 + 2);
                c53.grass = true;
                break;
            case 6:
                // CASE 6
                worldCell c61 = (worldCell) withId(xDimCellspace / 2 - 1, xDimCellspace / 2 + 2);
                c61.grass = true;
                worldCell c62 = (worldCell) withId(xDimCellspace / 2, xDimCellspace / 2 + 2);
                c62.sheep = true;
                worldCell c63 = (worldCell) withId(xDimCellspace / 2 + 1, xDimCellspace / 2 + 2);
                c63.grass = true;
                worldCell c64 = (worldCell) withId(xDimCellspace / 3, xDimCellspace / 3);
                c64.grass = true;
                worldCell c65 = (worldCell) withId(xDimCellspace / 3, xDimCellspace / 3 + 1);
                c65.sheep = true;
                worldCell c66 = (worldCell) withId(xDimCellspace / 3, xDimCellspace / 3 - 1);
                c66.grass = true;
                worldCell c67 = (worldCell) withId(2 * xDimCellspace / 3, 2 * xDimCellspace / 3);
                c67.grass = true;
            case 7:
                // CASE 7
                worldCell c71 = (worldCell) withId(xDimCellspace / 2 - 1, xDimCellspace / 2 + 2);
                c71.grass = true;
                worldCell c72 = (worldCell) withId(xDimCellspace / 2, xDimCellspace / 2 + 2);
                c72.snake = true;
                worldCell c73 = (worldCell) withId(xDimCellspace / 2 + 1, xDimCellspace / 2 + 2);
                c73.grass = true;
                worldCell c74 = (worldCell) withId(xDimCellspace / 3, xDimCellspace / 3);
                c74.grass = true;
                worldCell c75 = (worldCell) withId(xDimCellspace / 3, xDimCellspace / 3 + 1);
                c75.snake = true;
                worldCell c76 = (worldCell) withId(xDimCellspace / 3, xDimCellspace / 3 - 1);
                c76.grass = true;
                worldCell c77 = (worldCell) withId(2 * xDimCellspace / 3, 2 * xDimCellspace / 3);
                c77.grass = true;
        }

        hideAll(); // hides only components so far

        // Do the couplings
        doNeighborToNeighborCoupling();
        doBoundaryToBoundaryCoupling();

        coupleOneToAll(this, "stop", "stop");
        coupleOneToAll(this, "start", "start");

    }

    public static void main(String args[]) {

        coordinator r = new coordinator(new SheepGrassCellSpace());
        r.initialize();
        r.simulate(10000);
        System.exit(0);
    }

    /**
     * Add couplings among boundary cells to make the cell space wrapped
     */
    private void doBoundaryToBoundaryCoupling() {
        // top and bottom rows
        for (int x = 1; x < xDimCellspace - 1; x++) {
            // (x,0) -- bottom to top
            addCoupling(withId(x, 0), "outS", withId(x, yDimCellspace - 1), "inN");
            addCoupling(withId(x, 0), "outSW", withId(x - 1, yDimCellspace - 1), "inNE");
            addCoupling(withId(x, 0), "outSE", withId(x + 1, yDimCellspace - 1), "inNW");

            // (x,29) -- top to bottom
            addCoupling(withId(x, yDimCellspace - 1), "outN", withId(x, 0), "inS");
            addCoupling(withId(x, yDimCellspace - 1), "outNE", withId(x + 1, 0), "inSW");
            addCoupling(withId(x, yDimCellspace - 1), "outNW", withId(x - 1, 0), "inSE");
        }

        // west and east columns
        for (int y = 1; y < yDimCellspace - 1; y++) {
            // (0,y) -- West - east
            addCoupling(withId(0, y), "outW", withId(xDimCellspace - 1, y), "inE");
            addCoupling(withId(0, y), "outSW", withId(xDimCellspace - 1, y - 1), "inNE");
            addCoupling(withId(0, y), "outNW", withId(xDimCellspace - 1, y + 1), "inSE");

            // (29,y) -- West - east
            addCoupling(withId(xDimCellspace - 1, y), "outE", withId(0, y), "inW");
            addCoupling(withId(xDimCellspace - 1, y), "outNE", withId(0, y + 1), "inSW");
            addCoupling(withId(xDimCellspace - 1, y), "outSE", withId(0, y - 1), "inNW");
        }
        // corners
        // (0, 0)
        addCoupling(withId(0, 0), "outNW", withId(xDimCellspace - 1, 1), "inSE");
        addCoupling(withId(0, 0), "outW", withId(xDimCellspace - 1, 0), "inE");
        addCoupling(withId(0, 0), "outSW", withId(xDimCellspace - 1, yDimCellspace - 1), "inNE");
        addCoupling(withId(0, 0), "outS", withId(0, yDimCellspace - 1), "inN");
        addCoupling(withId(0, 0), "outSE", withId(1, yDimCellspace - 1), "inNW");
        // (29, 0)
        addCoupling(withId(xDimCellspace - 1, 0), "outSW", withId(xDimCellspace - 2, yDimCellspace - 1), "inNE");
        addCoupling(withId(xDimCellspace - 1, 0), "outE", withId(0, 0), "inW");
        addCoupling(withId(xDimCellspace - 1, 0), "outSE", withId(0, yDimCellspace - 1), "inNW");
        addCoupling(withId(xDimCellspace - 1, 0), "outS", withId(xDimCellspace - 1, yDimCellspace - 1), "inN");
        addCoupling(withId(xDimCellspace - 1, 0), "outNE", withId(0, 1), "inSW");
        // (0, 29)
        addCoupling(withId(0, yDimCellspace - 1), "outSW", withId(xDimCellspace - 1, yDimCellspace - 2), "inNE");
        addCoupling(withId(0, yDimCellspace - 1), "outW", withId(xDimCellspace - 1, yDimCellspace - 1), "inE");
        addCoupling(withId(0, yDimCellspace - 1), "outNE", withId(1, 0), "inSW");
        addCoupling(withId(0, yDimCellspace - 1), "outN", withId(0, 0), "inS");
        addCoupling(withId(0, yDimCellspace - 1), "outNW", withId(xDimCellspace - 1, 0), "inSE");
        // (29, 29)
        addCoupling(withId(xDimCellspace - 1, yDimCellspace - 1), "outNW", withId(xDimCellspace - 2, 0), "inSE");
        addCoupling(withId(xDimCellspace - 1, yDimCellspace - 1), "outE", withId(0, yDimCellspace - 1), "inW");
        addCoupling(withId(xDimCellspace - 1, yDimCellspace - 1), "outSE", withId(0, yDimCellspace - 2), "inNW"); // Xiaolin
                                                                                                                  // Hu,
                                                                                                                  // 10/16/2016
        addCoupling(withId(xDimCellspace - 1, yDimCellspace - 1), "outN", withId(xDimCellspace - 1, 0), "inS");
        addCoupling(withId(xDimCellspace - 1, yDimCellspace - 1), "outNE", withId(0, 0), "inSW");
    }

    /**
     * Get the x and y coordinate (int[2]) of a neighbor cell based on the direction
     * in a wrapped cell space
     * 
     * @param myCell:    the center cell
     * @param direction: the direction defines which neighbor cell to get. 0 - N; 1
     *                   - NE; 2 - E; ... (clokewise)
     * @return the x and y coordinate
     */
    public int[] getNeighborXYCoord(TwoDimCell myCell, int direction) {
        int[] myneighbor = new int[2];
        int tempXplus1 = myCell.getXcoord() + 1;
        int tempXminus1 = myCell.getXcoord() - 1;
        int tempYplus1 = myCell.getYcoord() + 1;
        int tempYminus1 = myCell.getYcoord() - 1;

        if (tempXplus1 >= xDimCellspace)
            tempXplus1 = 0;

        if (tempXminus1 < 0)
            tempXminus1 = xDimCellspace - 1;

        if (tempYplus1 >= yDimCellspace)
            tempYplus1 = 0;

        if (tempYminus1 < 0)
            tempYminus1 = yDimCellspace - 1;

        // N
        if ((direction == 0)) {
            myneighbor[0] = myCell.getXcoord();
            myneighbor[1] = tempYplus1;
        }
        // NE
        else if ((direction == 1)) {
            myneighbor[0] = tempXplus1;
            myneighbor[1] = tempYplus1;
        }
        // E
        else if ((direction == 2)) {
            myneighbor[0] = tempXplus1;
            myneighbor[1] = myCell.getYcoord();
        }
        // SE
        else if ((direction == 3)) {
            myneighbor[0] = tempXplus1;
            myneighbor[1] = tempYminus1;
        }
        // S
        else if ((direction == 4)) {
            myneighbor[0] = myCell.getXcoord();
            myneighbor[1] = tempYminus1;
        }
        // SW
        else if ((direction == 5)) {
            myneighbor[0] = tempXminus1;
            myneighbor[1] = tempYminus1;
        }
        // W
        else if ((direction == 6)) {
            myneighbor[0] = tempXminus1;
            myneighbor[1] = myCell.getYcoord();
        }
        // NW
        // ( (direction == 7) )
        else {
            myneighbor[0] = tempXminus1;
            myneighbor[1] = tempYplus1;
        }
        return myneighbor;
    }

    public int directionFromCellToCoords(TwoDimCell myCell, int x2, int y2) {
        int tempXplus1 = myCell.getXcoord() + 1;
        int tempXminus1 = myCell.getXcoord() - 1;
        int tempYplus1 = myCell.getYcoord() + 1;
        int tempYminus1 = myCell.getYcoord() - 1;

        if (tempXplus1 >= xDimCellspace)
            tempXplus1 = 0;
        if (tempXminus1 < 0)
            tempXminus1 = xDimCellspace - 1;
        if (tempYplus1 >= yDimCellspace)
            tempYplus1 = 0;
        if (tempYminus1 < 0)
            tempYminus1 = yDimCellspace - 1;

        int dir = -1;
        if (myCell.getXcoord() == x2) {
            if (tempYplus1 == y2)
                return 0; // N
            else if (tempYminus1 == y2)
                return 4; // S
        } else if (tempXplus1 == x2) {
            return 2; // E
        } else if (tempXminus1 == x2) {
            return 6; // W
        }

        if (dir != -1) {
            return dir;
        } else {
            System.out.println("Error in directionFromCellToCoords: not neighbors");
            return -1;
        }

        // int x1 = myCell.getXcoord();
        // int y1 = myCell.getYcoord();

        // // Compute wrapped differences
        // int dx = x2 - x1;
        // int dy = y2 - y1;

        // // Wrap X
        // if (dx == 1 || dx == -(xDimCellspace - 1)) dx = 1;
        // else if (dx == -1 || dx == (xDimCellspace - 1)) dx = -1;
        // else dx = 0;

        // // Wrap Y
        // if (dy == 1 || dy == -(yDimCellspace - 1)) dy = 1;
        // else if (dy == -1 || dy == (yDimCellspace - 1)) dy = -1;
        // else dy = 0;

        // int dir;

        // if (dx == 0 && dy == 1) dir = 0; // N
        // else if (dx == 1 && dy == 1) dir = 1; // NE
        // else if (dx == 1 && dy == 0) dir = 2; // E
        // else if (dx == 1 && dy == -1) dir = 3; // SE
        // else if (dx == 0 && dy == -1) dir = 4; // S
        // else if (dx == -1 && dy == -1) dir = 5; // SW
        // else if (dx == -1 && dy == 0) dir = 6; // W
        // else if (dx == -1 && dy == 1) dir = 7; // NW
        // else throw new IllegalArgumentException("Coordinates are not neighbors");

        // return dir;
    }
}
// End SheepGrassCellSpace
