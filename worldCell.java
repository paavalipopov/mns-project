package FinalProject2025.PPopov;

import simView.*;
import genDevs.modeling.*;
import genDevs.simulation.*;
import GenCol.*;
import genDevs.plots.*;
import java.util.*;
import java.util.List;
import java.awt.*;
import java.text.*;
import java.io.*;
import statistics.*;
import quantization.*;
import twoDCellSpace.TwoDimCell;

public class worldCell extends TwoDimCell {

	newCellGridView cellGridView;
	SheepGrassCellSpace space;
	GlobalRef globalRef = GlobalRef.getInstance();

	// boolean flags for initialization
	public boolean sheep = false;
	public boolean snake = false;
	public boolean grass = false;

	// sheep timers (snake sheep use toMoveTime and toDieTime too)
	protected double toMoveTime = globalRef.sheepMoveT;
	protected double toDieTime = globalRef.sheepLifeT;
	protected double toReproduceTime = globalRef.sheepReproduceT;

	// snake sheep tail coordinates
	public int[] tail_coords;
	// snake sheep lives
	public int lives;
	public boolean was_grass;
	public boolean accepted;
	public boolean reproduced;

	public worldCell() {
		this(0, 0);
	}

	public worldCell(int xcoord, int ycoord) {
		super(new Pair(xcoord, ycoord));

		// Add ports not in TwoDimCell
	} // End cell constructor

	public void initialize() {
		space = (SheepGrassCellSpace) getParent();
		cellGridView = ((SheepGrassCellSpace) getParent()).plot.getCellGridView();

		//// GRASS
		if (grass) {
			cellGridView.drawCellToScale(x_pos, y_pos, Color.green);
			holdIn("grass", globalRef.grassReproduceT);
			globalRef.state[xcoord][ycoord] = "grass";
			//// SHEEP
		} else if (sheep) {
			cellGridView.drawCellToScale(x_pos, y_pos, Color.red);
			toMoveTime = globalRef.sheepMoveT;
			toDieTime = globalRef.sheepLifeT;
			toReproduceTime = globalRef.sheepReproduceT;
			holdIn("sheep_think", 0);
			globalRef.state[xcoord][ycoord] = "sheep";
			//// SNAKE
		} else if (snake) {
			cellGridView.drawCellToScale(x_pos, y_pos, Color.black);
			toMoveTime = globalRef.snakeMoveT;
			toDieTime = globalRef.snakeLifeT;
			tail_coords = null;
			lives = 0;
			holdIn("snake_think", 0);
			globalRef.state[xcoord][ycoord] = "snake";
			//// BLANK
		} else {
			if (space.grassEverywhere) {
				cellGridView.drawCellToScale(x_pos, y_pos, Color.green);
				holdIn("grass", globalRef.grassReproduceT);
				globalRef.state[xcoord][ycoord] = "grass";
				return;
			} else {
				cellGridView.drawCellToScale(x_pos, y_pos, Color.white);
				passivateIn("blank");
				globalRef.state[xcoord][ycoord] = "blank";
			}
		}
	}

	private boolean neighborIsBlank(int dir) {
		int[] nxy = space.getNeighborXYCoord(this, dir);
		return "blank".equals(globalRef.state[nxy[0]][nxy[1]]);
	}

	private boolean neighborIsGrass(int dir) {
		int[] nxy = space.getNeighborXYCoord(this, dir);
		return "grass".equals(globalRef.state[nxy[0]][nxy[1]]);
	}

	private boolean neighborIsAvailableForSheep(int dir) {
		int[] nxy = space.getNeighborXYCoord(this, dir);
		String s = globalRef.state[nxy[0]][nxy[1]];
		return "blank".equals(s) || "grass".equals(s);
	}

	public void deltext(double e, message x) {
		Continue(e);
		if (somethingOnPort(x, "start")) {
			holdIn("active", 0);
		} else if (somethingOnPort(x, "stop")) {
			passivate();
		} else { // Message from neighbor cell
			for (int i = 0; i < x.getLength(); i++) {
				content c = x.read(i);
				Object v = c.getValue();
				if (!(v instanceof entity))
					continue;
				entity ent = (entity) v;
				String tag = ent.getName();

				// GRASS
				if ("grass".equals(tag)) {
					if (phaseIs("blank")) {
						holdIn("grass", globalRef.grassReproduceT);
						cellGridView.drawCellToScale(x_pos, y_pos, Color.green);
						globalRef.state[xcoord][ycoord] = "grass";
					}
				}

				// SHEEP
				if ("sheep".equals(tag)) {
					SheepMessage sm = (SheepMessage) v;
					if (phaseIs("blank") || phaseIs("grass")) {
						globalRef.state[xcoord][ycoord] = "sheep";
						toDieTime = sm.dieTime;
						toReproduceTime = sm.repTime;
						toMoveTime = globalRef.sheepMoveT;
						holdIn("sheep_think", 0);
						cellGridView.drawCellToScale(x_pos, y_pos, Color.red);
						// mark in the registry that this cell has accepted a sheep
						globalRef.incoming_accept[sm.origin[0]][sm.origin[1]] = true; // add a reference to globalRef
																						// incoming_ref
						// System.out.println("Sheep accepted at cell (" + xcoord + ", " + ycoord + ") from ("
						// + sm.origin[0] + ", " + sm.origin[1] + ")");
					} else {
						// busy cell, reject sheep by doing nothing
						globalRef.incoming_accept[sm.origin[0]][sm.origin[1]] = false;
						// System.out.println("Sheep rejected at cell (" + xcoord + ", " + ycoord + ") from (" 
						// + sm.origin[0] + ", " + sm.origin[1] + ")");
					}
				}

				// SNAKE
				if ("snake".equals(tag)) {
					SnakeMessage sm = (SnakeMessage) v;
					if (phaseIs("blank") || phaseIs("grass")) {
						globalRef.state[xcoord][ycoord] = "snake";
						toDieTime = sm.dieTime;
						lives = sm.lives;
						// toMoveTime = globalRef.snakeMoveT;
						toMoveTime = globalRef.variable_snake_speed(lives);
						if (sm.origin == null) {
							// reproduction case
							tail_coords = null;
						} else {
							// moving case
							tail_coords = new int[] { sm.origin[0], sm.origin[1] };
						}
						// moving logic for grass/non-gras cells:
						// tell tail to die if this cell is not grass (it's equivalent to moving one
						// cell), otherwise do nothing
						if (phaseIs("blank")) {
							was_grass = false;
							// moving into blank, so tail must die in snake_move_tail
							holdIn("snake_call_tail", 0);
						} else {
							// moving into grass, so tail stays as is
							was_grass = true;
							holdIn("snake_call_tail", 0);
						}
						cellGridView.drawCellToScale(x_pos, y_pos, Color.black);
						// mark in the registry that this cell has accepted a snake
						if (sm.origin != null) {
							globalRef.incoming_accept[sm.origin[0]][sm.origin[1]] = true; // add a reference to
																							// globalRef
																							// incoming_ref
						}
						// System.out.println("Snake accepted at cell (" + xcoord + ", " + ycoord + ")
						// from ("
						// + sm.origin[0] + ", " + sm.origin[1] + ")");
					} else {
						// busy cell, reject snake by doing nothing
						if (sm.origin != null) {
							globalRef.incoming_accept[sm.origin[0]][sm.origin[1]] = false;
						}
					}
				}
				if ("die".equals(tag)) {
					if (!phaseIs("snake_tail")) {
						// System.out.println("Received die message in non-tail phase at cell (" +
						// xcoord + ", " + ycoord + ")");
					}
					// check if this cell is the end of the snake
					if (lives == 0) {
						// if no tail, just clear this cell
						// TODO: add a chance of grass spawning using GlobalRef.snakeGrassChance

						cellGridView.drawCellToScale(x_pos, y_pos, Color.white);
						globalRef.state[xcoord][ycoord] = "blank";
						passivateIn("blank");
					} else {
						holdIn("snake_tail_die", 0);
					}
				}

				if ("move_tail".equals(tag)) {
					if (!phaseIs("snake_wait")) {
						// System.out.println("Received move_tail message in non-wait phase at cell (" +
						// xcoord + ", " + ycoord + ")");
					} else {
						if (reproduced) {
							// if reproduced, just reset to think without clearing this cell
							reproduced = false;
							toMoveTime = globalRef.snakeMoveT;
							holdIn("snake_think", 0);
							// System.out.println("Snake reproduced at cell (" + xcoord + ", " + ycoord +
							// ")");
						} else {
							cellGridView.drawCellToScale(x_pos, y_pos, Color.lightGray);
							globalRef.state[xcoord][ycoord] = "snake";
							passivateIn("snake_tail");
							// System.out.println("Snake moved from cell (" + xcoord + ", " + ycoord + ")");
						}
					}
				}
			}
		} //
	}

	public void deltint() {
		toReproduceTime -= sigma;
		toMoveTime -= sigma;
		toDieTime -= sigma;

		/// GRASS
		if (phaseIs("grass")) {
			holdIn("grass", globalRef.grassReproduceT);
		}

		/// SHEEP
		if (phaseIs("sheep_think")) {
			double minTime = Math.min(toReproduceTime, Math.min(toMoveTime, toDieTime));

			if (toReproduceTime <= minTime) {
				holdIn("sheep_rep", toReproduceTime);
			} else if (toMoveTime <= minTime) {
				holdIn("sheep_go", toMoveTime);
			} else {
				holdIn("sheep_die", toDieTime);
			}
		} else if (phaseIs("sheep_die")) {
			cellGridView.drawCellToScale(x_pos, y_pos, Color.white);
			globalRef.state[xcoord][ycoord] = "blank";
			passivateIn("blank");
		} else if (phaseIs("sheep_rep")) {
			// reset reproduce time and think
			toReproduceTime = globalRef.sheepReproduceT;
			holdIn("sheep_think", 0);
		} else if (phaseIs("sheep_go")) {
			// check if any neighbor has accepted this cell in the registry, erase sheep
			// from here if so, reset timers and think otherwise
			boolean accepted = globalRef.incoming_accept[xcoord][ycoord];
			if (accepted) {
				cellGridView.drawCellToScale(x_pos, y_pos, Color.white);
				globalRef.state[xcoord][ycoord] = "blank";
				passivateIn("blank");
				// System.out.println("Sheep moved from cell (" + xcoord + ", " + ycoord + ")");
			} else {
				holdIn("sheep_wait", globalRef.waitTime);
			}
		} else if (phaseIs("sheep_wait")) {
			boolean accepted = globalRef.incoming_accept[xcoord][ycoord];
			if (accepted) {
				cellGridView.drawCellToScale(x_pos, y_pos, Color.white);
				globalRef.state[xcoord][ycoord] = "blank";
				passivateIn("blank");
				// System.out.println("Sheep moved from cell (" + xcoord + ", " + ycoord + ")");
			} else {
				toMoveTime = globalRef.sheepMoveT;
				holdIn("sheep_think", 0);
				globalRef.state[xcoord][ycoord] = "sheep";
				// System.out.println("Sheep stay at cell (" + xcoord + ", " + ycoord + ")");
			}
		}

		// SNAKE
		if (phaseIs("snake_think")) {
			globalRef.incoming_accept[xcoord][ycoord] = false;
			globalRef.state[xcoord][ycoord] = "snake";

			double minTime = Math.min(toMoveTime, toDieTime);
			if (toMoveTime <= minTime) {
				holdIn("snake_go", toMoveTime);
			} else {
				holdIn("snake_die", toDieTime);
			}
		} else if (phaseIs("snake_call_tail")) {
			if (was_grass) {
				// moving into grass, so tail stays as is
				holdIn("snake_think", 0);
			} else {
				// moving into blank, so tail must die in snake_move_tail
				holdIn("snake_move_tail", 0);
			}
		} else if (phaseIs("snake_die")) {
			if (lives == 0) {
				// if no tail, just clear this cell
				// TODO: add a chance of grass spawning using GlobalRef.snakeGrassChance
				cellGridView.drawCellToScale(x_pos, y_pos, Color.white);
				globalRef.state[xcoord][ycoord] = "blank";
				passivateIn("blank");
			} else {
				lives -= 1;
				toDieTime = globalRef.snakeLifeT;
				holdIn("snake_think", 0);
			}
		} else if (phaseIs("snake_tail_die")) {
			if (lives == 0) {
				// if no tail, just clear this cell
				// TODO: add a chance of grass spawning using GlobalRef.snakeGrassChance
				cellGridView.drawCellToScale(x_pos, y_pos, Color.white);
				globalRef.state[xcoord][ycoord] = "blank";
				passivateIn("blank");
			} else {
				lives -= 1;
				passivateIn("snake_tail");
			}
		} else if (phaseIs("snake_move_tail")) {
			holdIn("snake_think", 0);
		} else if (phaseIs("snake_go")) {
			// check if any neighbor has accepted this cell in the registry,
			// reset timers and think otherwise
			boolean accepted = globalRef.incoming_accept[xcoord][ycoord];
			if (accepted) {
				if (reproduced) {
					// if reproduced, just reset to think without clearing this cell
					reproduced = false;
					toMoveTime = globalRef.snakeMoveT;
					holdIn("snake_think", 0);
					// System.out.println("Snake reproduced at cell (" + xcoord + ", " + ycoord +
					// ")");
				} else {
					cellGridView.drawCellToScale(x_pos, y_pos, Color.lightGray);
					globalRef.state[xcoord][ycoord] = "snake";
					passivateIn("snake_tail");
					// System.out.println("Snake moved from cell (" + xcoord + ", " + ycoord + ")");
				}
			} else {
				holdIn("snake_wait", globalRef.waitTime);
			}
		} else if (phaseIs("snake_wait")) {
			toMoveTime = globalRef.snakeMoveT;
			holdIn("snake_think", 0);
			globalRef.state[xcoord][ycoord] = "snake";
			// System.out.println("Snake stay at cell (" + xcoord + ", " + ycoord + ")");
		}
	}

	public void deltcon(double e, message x) {
		deltint();
		deltext(e, x);
	}

	public class SheepMessage extends entity {
		public int[] origin; // the cell where the sheep comes from
		public double dieTime;
		public double repTime;

		public SheepMessage(int[] origin, double dieT, double repT) {
			super("sheep");
			this.origin = origin;
			dieTime = dieT;
			repTime = repT;
		}
	}

	public class SnakeMessage extends entity {
		public int[] origin; // the cell where the sheep comes from
		public double dieTime;
		public Integer lives;

		public SnakeMessage(int[] origin, double dieT, Integer livs) {
			super("snake");
			this.origin = origin;
			dieTime = dieT;
			lives = livs;
		}
	}

	public message out() {
		/// GRASS
		message m = super.out();
		if (phaseIs("grass")) {
			int[] dirs = GlobalRef.shuffledDirs8();
			for (int d : dirs) {
				if (neighborIsBlank(d)) {
					m.add(makeContent(portNameFromDir(d), new entity("grass")));
					break; // one new grass only
				}
			}
		}

		/// SHEEP (with blindfold, walks randomly)
		if (phaseIs("sheep_go")) {
			int[] dirs = GlobalRef.shuffledDirs8();
			for (int d : dirs) {
				if (neighborIsGrass(d)) {
					m.add(makeContent(portNameFromDir(d), new SheepMessage(new int[] { xcoord, ycoord },
							globalRef.sheepLifeT, toReproduceTime - sigma)));
					break; // one cell only
				}
				if (neighborIsAvailableForSheep(d)) {
					m.add(makeContent(portNameFromDir(d), new SheepMessage(new int[] { xcoord, ycoord },
							toDieTime - sigma, toReproduceTime - sigma)));
					break; // one cell only
				}
			}
		}
		if (phaseIs("sheep_rep")) {
			int[] dirs = GlobalRef.shuffledDirs8();
			for (int d : dirs) {
				if (neighborIsAvailableForSheep(d)) {
					m.add(makeContent(portNameFromDir(d), new SheepMessage(new int[] { xcoord, ycoord },
							globalRef.sheepLifeT, globalRef.sheepReproduceT)));
					break; // one new sheep only
				}
			}
		}

		/// SNAKE
		if (phaseIs("snake_go")) {

			boolean found_grass = false;
			int[] dirs = GlobalRef.shuffledDirs4();
			for (int d : dirs) {
				if (neighborIsGrass(d)) {
					// "grow" into grass cell
					found_grass = true;
					if (GlobalRef.nextDouble() < globalRef.snakeRepChance) {
						// reproduce instead of moving
						reproduced = true;
						m.add(makeContent(portNameFromDir(d), new SnakeMessage(null,
								globalRef.snakeLifeT, 0))); // increase lives when reproducing
						break; // one cell only
					} else {
						reproduced = false;
						m.add(makeContent(portNameFromDir(d), new SnakeMessage(new int[] { xcoord, ycoord },
								globalRef.snakeLifeT, lives + 1))); // increase lives when eating grass
					}
					break; // one cell only
				}
			}
			if (!found_grass) {
				for (int d : dirs) {
					if (neighborIsAvailableForSheep(d)) {
						m.add(makeContent(portNameFromDir(d), new SnakeMessage(new int[] { xcoord, ycoord },
								toDieTime - sigma, lives)));
						reproduced = false;
						break; // one cell only
					}
				}
			}
		}
		if (phaseIs("snake_die") || phaseIs("snake_tail_die")) {
			if (lives == 0) {
				if (tail_coords == null) {
					// System.out.println(
					// "Error: tail_coords is null at snake_die/snake_tail_die with lives == 0 at
					// cell (" + xcoord
					// + ", " + ycoord + ")");
				}
				return m; // no output if last
			} else if (tail_coords != null) {
				// send die message to next tail cell
				String port_name = portNameFromDir(
						space.directionFromCellToCoords(this, tail_coords[0], tail_coords[1]));
				m.add(makeContent(port_name, new entity("die")));
			}
		}
		if (phaseIs("snake_move_tail")) {
			// assert tail_coords != null : "tail_coords must not null at snake_move_tail";
			if (tail_coords != null) {
				// send move_tail message to next tail cell
				String port_name = portNameFromDir(
						space.directionFromCellToCoords(this, tail_coords[0], tail_coords[1]));
				m.add(makeContent(port_name, new entity("die")));
			}
		}

		if (phaseIs("snake_call_tail")) {
			if (tail_coords != null) {
				// send move_tail message to next tail cell
				String port_name = portNameFromDir(
						space.directionFromCellToCoords(this, tail_coords[0], tail_coords[1]));
				m.add(makeContent(port_name, new entity("move_tail")));
			} else {
				// System.out.println("Error: tail_coords is null in snake_call_tail at cell ("
				// + xcoord + ", " + ycoord + ")");
			}
		}

		return m;
	}

	private String portNameFromDir(int dir) {
		switch (dir) {
			case 0:
				return "outN";
			case 1:
				return "outNE";
			case 2:
				return "outE";
			case 3:
				return "outSE";
			case 4:
				return "outS";
			case 5:
				return "outSW";
			case 6:
				return "outW";
			case 7:
				return "outNW";
			default:
				throw new IllegalArgumentException("bad dir: " + dir);
		}
	}

} // End class lightSpreadCell
