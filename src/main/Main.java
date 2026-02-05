/*
 * Chelsea Francois
 * COT 3100C-24 Final Project
 * Conway's Game of Life Simulation
*/
package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class Main {
	static boolean cells[][]; // Keeps track of the tiles
	static int FPS = 1; // Control the speed of the game
	static Thread gameThread;
	static double chance = 2; // Changes the initial spawn frequency
	static int size = 40; // Size of grid
	static int scale = 20; // Scale of grid/program
	static int height;
	static int width;
	static boolean delete = true; // Control whether the player is deleting or adding tiles
	static boolean pause = true; // Control whether the game is paused or not

	// Allows the user to either add or delete tiles on the grid
	// depending on if delete is toggled true or false.
	static MouseAdapter ma = new MouseAdapter() {
		public void mouseDragged(MouseEvent e) {
			// Prevent mouseDragged input being read from off screen
			if (e.getX() > window1.getInsets().left && e.getX() < width - scale - window1.getInsets().left) {
				if (e.getY() > window1.getInsets().top && e.getY() <= height + window1.getInsets().top / 2) {
					int c, r;
					c = Math.round((e.getX() - window1.getInsets().left) / scale);

					r = Math.round((e.getY() - window1.getInsets().top + scale) / scale) - 1;

					cells[r][c] = delete;
					game.repaint();
				}
			}
		}

		public void mouseClicked(MouseEvent e) {
			int c, r;
			c = Math.round((e.getX() - window1.getInsets().left) / scale);

			r = Math.round((e.getY() - window1.getInsets().top + scale) / scale) - 1;

			cells[r][c] = delete;
			game.repaint();

		}
	};

	// Default rules
	static int underpop = 1; // A cell dies from under population with <= 1 neighbors.
	static int overpop = 4; // A cell dies from over population with >= 4 neighbors.
	static int live = 3; // A cell is born with exactly 3 neighbors.

	// Counting the generations
	static int generation = 0;

	static JLabel gen = new JLabel("Generation: " + generation, SwingConstants.LEFT);
	static JLabel pop = new JLabel("Population: 0", SwingConstants.LEFT);

	static JFrame window1 = new JFrame(); // Game of Life viewpoint

	static JFrame window2 = new JFrame(); // Controls viewpoint

	static JPanel controls = new JPanel(); // Allows user to manipulate the game

	static JPanel game = new JPanel() { // Displays the game
		@Override
		public void paintComponent(Graphics g) {

			super.paintComponent(g);

			Graphics2D g2 = (Graphics2D) g;
			for (int r = 0; r < size; r++) {
				for (int c = 0; c < size; c++) {
					if (cells[r][c]) {
						g.setColor(Color.white);
						g.fillRect(c * scale, r * scale, scale, scale);
					}
					g.setColor(Color.gray);
					g.drawRect(c * scale, r * scale, scale, scale);

				}
			}
			g2.dispose();

		}
	};

	public static void main(String[] args) {
		window1.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		window1.setResizable(false);
		window1.setTitle("Game of Life");

		window2.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		window2.setTitle("Controls");

		// Account for screen height
		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		double h = screenSize.getHeight();
		if (h < 1000)
			scale = 10;

		// Packing allows insets to be specified by the system,
		// allowing the preferred size to be manipulated appropriately.
		// This is necessary because otherwise, everything painted on the JPanel will
		// not be shown.
		window1.pack();
		height = size * scale + window1.getInsets().top - scale;
		width = (size + 1) * scale + (window1.getInsets().left * 2);
		if (h < 1000)
			height -= scale; // Account for screen height
		window1.setPreferredSize(new Dimension(height + 5, width + 4));

		// Initializing control buttons, labels, and spinners. Every variable can go up
		// to 120.
		JButton pauseB = new JButton();
		JButton clearB = new JButton();
		JButton randomB = new JButton();
		JButton deleteB = new JButton();
		JLabel rateL = new JLabel("Speed: ", SwingConstants.RIGHT);
		JSpinner rate = new JSpinner(new SpinnerNumberModel(FPS, 1, 120, 1));
		JLabel underpopL = new JLabel("Underpopulation: ", SwingConstants.RIGHT);
		JSpinner underpopS = new JSpinner(new SpinnerNumberModel(underpop, 1, 120, 1));
		JLabel overpopL = new JLabel("Overpopulation: ", SwingConstants.RIGHT);
		JSpinner overpopS = new JSpinner(new SpinnerNumberModel(overpop, 1, 120, 1));
		JLabel liveL = new JLabel("Birth: ", SwingConstants.RIGHT);
		JSpinner liveS = new JSpinner(new SpinnerNumberModel(live, 1, 120, 1));

		initializeButtons(pauseB, clearB, randomB, deleteB);
		initializeSpinners(rate, underpopS, overpopS, liveS);

		// Customize how buttons look
		pauseB.setText("Start");
		clearB.setText("Clear");
		randomB.setText("Random");
		deleteB.setText("Delete");

		pauseB.setBackground(Color.black);
		clearB.setBackground(Color.black);
		randomB.setBackground(Color.black);
		deleteB.setBackground(Color.black);

		pauseB.setForeground(Color.white);
		clearB.setForeground(Color.white);
		randomB.setForeground(Color.white);
		deleteB.setForeground(Color.white);

		// Customize how panels look
		game.setBackground(Color.black);
		controls.setBackground(Color.white);

		// Add components to controls
		controls.add(pauseB);
		controls.add(rateL);
		controls.add(rate);
		controls.add(clearB);
		controls.add(underpopL);
		controls.add(underpopS);
		controls.add(randomB);
		controls.add(overpopL);
		controls.add(overpopS);
		controls.add(deleteB);
		controls.add(liveL);
		controls.add(liveS);
		controls.add(gen);
		controls.add(pop);

		// Format controls
		controls.setLayout(new GridLayout(5, 3));

		// Add components to window1
		window1.add(game);
		window1.addMouseMotionListener(ma);
		window1.addMouseListener(ma);

		// Add component to window2
		window2.add(controls);

		window1.pack();
		window2.pack();

		window1.setLocationRelativeTo(null);
		window1.setVisible(true);

		window2.setVisible(true);

		startGrid();
		startGame();

	}

	// Set up the starting values
	// (spawning a random number of alive cells depending on chance).
	static void startGrid() {
		cells = new boolean[size][size];
		for (int r = 0; r < size; r++) {
			for (int c = 0; c < size; c++) {
				if (Math.random() < chance)
					cells[r][c] = false;
				else
					cells[r][c] = true;

			}
		}
	}

	// Calculate how many alive neighbors a cell has.
	static int neighbors(int r, int c) {
		int n = 0;
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				// Edge cases
				if ((r == 0 && i == -1) || (c == 0 && j == -1))
					continue;
				else if ((r == size - 1 && i == 1) || (c == size - 1 & j == 1))
					continue;
				else {
					if (i == 0 && j == 0)
						continue; // Skip if on current cell.
					if (cells[r + i][c + j])
						n++; // If cell is active, increase neighbor count.
				}
			}
		}
		return n;
	}

	// Create the next generation by calculating
	// whether each cell will die from over population or under population
	// or become alive with an exact number of neighbors.
	static void update() {
		boolean next[][] = new boolean[size][size];

		for (int r = 0; r < size; r++) {
			for (int c = 0; c < size; c++) {
				next[r][c] = cells[r][c];
			}
		}

		for (int r = 0; r < size; r++) {
			for (int c = 0; c < size; c++) {
				int neighbors = neighbors(r, c);
				if (cells[r][c]) {
					if (neighbors <= underpop || neighbors >= overpop)
						next[r][c] = false;

				} else {
					if (neighbors == live)
						next[r][c] = true;
				}
			}
		}

		for (int r = 0; r < size; r++) {
			for (int c = 0; c < size; c++) {
				cells[r][c] = next[r][c];
			}
		}
	}

	// Tracks the population on the board
	static int track() {
		int population = 0;
		for (int r = 0; r < size; r++) {
			for (int c = 0; c < size; c++) {
				if (cells[r][c])
					population++;
			}
		}
		return population;
	}

	// Initializes Buttons for their respective purposes.
	public static void initializeButtons(JButton p, JButton c, JButton r, JButton d) {
		// Pause the game if pause is false. Start the game if pause is true.
		p.setAction(new AbstractAction() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if (!pause) {
					pause = true;
					p.setText("Start");
				} else {
					pause = false;
					p.setText("Pause");
				}
			}
		});

		// Clear the grid.
		c.setAction(new AbstractAction() {

			@Override
			public void actionPerformed(ActionEvent e) {
				chance = 2;
				startGrid();
			}
		});

		// Create a randomized starting grid.
		r.setAction(new AbstractAction() {

			@Override
			public void actionPerformed(ActionEvent e) {
				chance = 0.5;
				startGrid();
			}
		});

		// Delete tiles when delete is true. Add tiles when delete is false.
		d.setAction(new AbstractAction() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if (delete) {
					delete = false;
					d.setText("Add");
				} else {
					delete = true;
					d.setText("Delete");
				}
			}
		});
	}

	// Initializes Spinners to manipulate their respective variable.
	public static void initializeSpinners(JSpinner r, JSpinner u, JSpinner o, JSpinner l) {
		r.addChangeListener(new ChangeListener() {

			@Override
			public void stateChanged(ChangeEvent e) {
				FPS = (int) r.getValue();
			}
		});

		u.addChangeListener(new ChangeListener() {

			@Override
			public void stateChanged(ChangeEvent e) {
				underpop = (int) u.getValue();
			}
		});

		o.addChangeListener(new ChangeListener() {

			@Override
			public void stateChanged(ChangeEvent e) {
				overpop = (int) o.getValue();
			}
		});

		l.addChangeListener(new ChangeListener() {

			@Override
			public void stateChanged(ChangeEvent e) {
				live = (int) l.getValue();
			}
		});
	}

	// Start the gameThread, allowing the game to run.
	public static void startGame() {

		gameThread = new Thread() {
			public void run() {
				double drawInterval = 1000000000 / FPS;
				double delta = 0;
				long lastTime = System.nanoTime();
				long currentTime;

				while (gameThread != null && !gameThread.isInterrupted()) {

					currentTime = System.nanoTime();

					delta += (currentTime - lastTime) / drawInterval;

					lastTime = currentTime;

					if (delta >= 1) {
						if (!pause) {
							drawInterval = 1000000000 / FPS; // Accounts for FPS change
							game.revalidate();
							game.repaint(); // Displays the grid
							generation++;

							gen.setText("Generation: " + generation);
							pop.setText("Population: " + track());
							update(); // Update the grid according to rules
							window1.setVisible(true);
						}

						delta--;
					}

				}
			}
		};
		gameThread.start();
	}

}