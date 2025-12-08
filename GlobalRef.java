package FinalProject2025.PPopov;

import genDevs.modeling.*;
import java.io.*;
import java.util.Random;

import GenCol.entity;

/**
 * This class defines an GlobalRef that makes it easy to find a cell and its
 * information, such as current state of the cell, and the cell's reference
 *
 * @author Xiaolin Hu
 * @Date: Sept. 2007
 */
public class GlobalRef {
  protected static int xDim;
  protected static int yDim;
  protected static GlobalRef _instance = null;

  public String[][] state;
  public IODevs[][] cell_ref;
  public boolean[][] incoming_accept;

  private static long seed = 42L;
  private static java.util.Random rng = new java.util.Random(seed);

  public static void setSeed(long s) {
    seed = s;
    rng = new java.util.Random(seed);
  }

  public static java.util.Random rng() {
    return rng;
  }

  public static int[] shuffledDirs8() {
    int[] dirs = new int[] { 0, 1, 2, 3, 4, 5, 6, 7 };
    // Fisher–Yates shuffle using the global RNG
    for (int i = dirs.length - 1; i > 0; i--) {
      int j = rng.nextInt(i + 1);
      int tmp = dirs[i];
      dirs[i] = dirs[j];
      dirs[j] = tmp;
    }
    return dirs;
  }

  public static int[] shuffledDirs4() {
    int[] dirs = new int[] { 0, 2, 4, 6 };
    // Fisher–Yates shuffle using the global RNG
    for (int i = dirs.length - 1; i > 0; i--) {
      int j = rng.nextInt(i + 1);
      int tmp = dirs[i];
      dirs[i] = dirs[j];
      dirs[j] = tmp;
    }
    return dirs;
  }

  public static double nextDouble() {
    return rng.nextDouble();
  }

  public double grassReproduceT = 2.0; // change to the appropriate value for your model

  public double sheepMoveT = 1.0; // change to the appropriate value for your model
  public double sheepLifeT = 3.0; // change to the appropriate value for your model
  public double sheepReproduceT = 4.0; // change to the appropriate value for your model

  public double snakeMoveT = 1.5; // change to the appropriate value for your model
  public double snakeLifeT = 3.0; // change to the appropriate value for your model
  public double snakeRepChance = 0.1; // change to the appropriate value for your model
  public double snakeGrassChance = 0.1; // change to the appropriate value for your model
  public double snakeSlowFactor = 0.05; // change to the appropriate value for your model

  public double waitTime = 0.01; // change to the appropriate value for your model

  public double variable_snake_speed(int lives) {
    double speed = snakeMoveT + snakeMoveT * (lives) * snakeSlowFactor;
    return speed;
  }

  private GlobalRef() {
  } // construction function

  public static GlobalRef getInstance() {
    if (_instance != null)
      return _instance;
    else {
      _instance = new GlobalRef();
      return _instance;
    }
  }

  public void setDim(int x, int y) {
    xDim = x;
    yDim = y;
    state = new String[xDim][yDim];
    cell_ref = new IODevs[xDim][yDim];
    incoming_accept = new boolean[xDim][yDim];
  }

}
