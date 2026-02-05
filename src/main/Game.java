package main;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

public class Game extends JPanel implements Runnable {
	
	static int size;
	static int scale;
	static double chance = 0.5; 			// Changes the initial spawn frequency
	static boolean cells[][];
	
	
	// FPS
	final int FPS = 60;
	Thread gameThread;
	
	public Game(int size, int scale, boolean cells[][]) {
		
		this.setBackground(Color.black);
		this.setDoubleBuffered(true); // lets drawing be used in buffer, helps with performance
		this.setFocusable(true);
	}
	
	public void startGameThread() {
		
		gameThread = new Thread(this);
		gameThread.start();
	}

	public void run() {
		
		double drawInterval = 1000000000 / FPS;
		double delta = 0;
		long lastTime = System.nanoTime();
		long currentTime;
		
		while(gameThread != null) {
			
			currentTime = System.nanoTime();
			
			delta += (currentTime - lastTime) / drawInterval;
			
			lastTime = currentTime;
			
			if(delta >= 1 ) {
				
				// Draw the screen with the updated info
				repaint();
				
				delta--;
			}
			
		}
	}
	
	public void paintComponent(Graphics g) {
		
		super.paintComponent(g);
		
		Graphics2D g2 = (Graphics2D)g;
		
		for(int r = 0; r < size; r++) {
			for(int c = 0; c < size; c++) {
				if(cells[r][c]) {
					g.setColor(Color.white);
					g.fillRect(c * scale, r * scale, scale, scale);
				}
			}
		}
		
		g2.dispose();
		
	}


// Set up the starting values (clearing the grid)
static void startGrid() {
	cells = new boolean[size][size];
	for(int r = 0; r < size; r++) {
		for(int c = 0; c < size; c++) {
			if(Math.random() < chance)
				cells[r][c] = false;
			else
				cells[r][c] = true;
		}
	}
}

// Calculate how many alive neighbors a cell has
static int neighbors(int r, int c) {
	int n = 0;
	for(int i = -1; i <= 1; i++) {
		for(int j = -1; j <= 1; j++) {
			// Edge cases
			if((r == 0 && i == -1) || (c == 0 && j == -1)) continue;
			else if((r == size - 1 && i == 1) || (c == size - 1 & j ==1)) continue;
			else {
				if(i == 0 && j == 0) continue;		// Skip if on current cell
				if(cells[r + i][c + j]) n++;		// If cell is active, increase neighbor count
			}
		}
	}
	return n;
}

// Create the next generation by calculating
// whether each cell will die from overpopulation or underpopulation
// or live
static void nextGen() {
	boolean next[][] = cells;
	for(int r = 0; r < size; r++) {
		for(int c = 0; c < size; c++) {
			int neighbors = neighbors(r, c);
			if(cells[r][c]) {
				if(neighbors < 2 || neighbors > 3) {
					next[r][c] = false;
				}
			} else {
				if(neighbors == 3)
					next[r][c] = true;
			}
		}
	}
	cells = next;
}

}














