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

	public boolean sheep = false;
	public boolean grass = false;

	protected double toMoveTime = globalRef.sheepMoveT;
	protected double toDieTime = globalRef.sheepLifeT;
	protected double toReproduceTime = globalRef.sheepReproduceT;

	public worldCell() {
		this(0, 0);
	}

	public worldCell(int xcoord, int ycoord) {
		super(new Pair(new Integer(xcoord), new Integer(ycoord)));

		// Add ports not in TwoDimCell
	} // End cell constructor

	public void initialize() {
		space = (SheepGrassCellSpace) getParent();
		cellGridView = ((SheepGrassCellSpace) getParent()).plot.getCellGridView();

		if (grass) {
			cellGridView.drawCellToScale(x_pos, y_pos, Color.green);
			holdIn("grass", globalRef.grassReproduceT);
			globalRef.state[xcoord][ycoord] = "grass";

		} else if (sheep) {
			cellGridView.drawCellToScale(x_pos, y_pos, Color.red);
			toMoveTime = globalRef.sheepMoveT;
			toDieTime = globalRef.sheepLifeT;
			toReproduceTime = globalRef.sheepReproduceT;
			holdIn("sheep_think", 0);
			globalRef.state[xcoord][ycoord] = "sheep";

		} else {
			cellGridView.drawCellToScale(x_pos, y_pos, Color.white);
			passivateIn("blank");
			globalRef.state[xcoord][ycoord] = "blank";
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
		// no need to update timers, since sheep is not affected by deltext
		// toReproduceTime -= e;
		// toMoveTime -= e;
		// toDieTime -= e;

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

				// incoming grass
				if ("grass".equals(tag)) {
					if (phaseIs("blank")) {
						holdIn("grass", globalRef.grassReproduceT);
						cellGridView.drawCellToScale(x_pos, y_pos, Color.green);
						globalRef.state[xcoord][ycoord] = "grass";
					}
				}

				// incoming sheep (moving or brand new)
				// if the sheep is accepted, update current cell, and add a reference to globalRef incoming_ref
				// otherwise do nothing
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
						globalRef.incoming_accept[sm.origin[0]][sm.origin[1]] = true;
					} else {
						// busy cell, reject sheep by doing nothing
						globalRef.incoming_accept[sm.origin[0]][sm.origin[1]] = false;
					}
				}

			}
		} //
	}

	public void deltint() {
		toReproduceTime -= sigma;
		toMoveTime -= sigma;
		toDieTime -= sigma;

		if (phaseIs("grass")) {
			holdIn("grass", globalRef.grassReproduceT);
		} else if (phaseIs("sheep_think")) {
			if (toReproduceTime < toMoveTime && toReproduceTime < toDieTime) {
				holdIn("sheep_rep", toReproduceTime);
			} else if (toMoveTime < toDieTime && toMoveTime < toReproduceTime) {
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
			// check if any neighbor has accepted this cell in the registry, erase sheep from here if so, reset timers and think otherwise
			boolean accepted = globalRef.incoming_accept[xcoord][ycoord];
			if (accepted) {
				cellGridView.drawCellToScale(x_pos, y_pos, Color.white);
				globalRef.state[xcoord][ycoord] = "blank";
				passivateIn("blank");
			} else {
				toMoveTime = globalRef.sheepMoveT;
				holdIn("sheep_think", 0);
			}

		}
	}

	public void deltcon(double e, message x) {
		deltext(e, x);
		deltint();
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

	public message out() {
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

		boolean foundGrass = false;
		if (phaseIs("sheep_go")) {
			int[] dirs = GlobalRef.shuffledDirs8();
			for (int d : dirs) {
				if (neighborIsGrass(d)) {
					m.add(makeContent(portNameFromDir(d), new SheepMessage(new int[] { xcoord, ycoord }, globalRef.sheepLifeT, toReproduceTime-sigma)));
					foundGrass = true;
					break; // one cell only
				}
			}
			if (!foundGrass) {
				for (int d : dirs) {
					if (neighborIsAvailableForSheep(d)) {
						m.add(makeContent(portNameFromDir(d), new SheepMessage(new int[] { xcoord, ycoord }, toDieTime-sigma, toReproduceTime-sigma)));
						break; // one cell only
					}
				}
			}
		}

		if (phaseIs("sheep_rep")) {
			int[] dirs = GlobalRef.shuffledDirs8();
			for (int d : dirs) {
				if (neighborIsAvailableForSheep(d)) {
					m.add(makeContent(portNameFromDir(d), new SheepMessage(new int[] { xcoord, ycoord }, globalRef.sheepLifeT, globalRef.sheepReproduceT)));
					break; // one new sheep only
				}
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
