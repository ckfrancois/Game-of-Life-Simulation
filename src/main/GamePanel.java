package main;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.io.File;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

public class GamePanel extends JPanel implements Runnable {
	
	// Screen Settings
	final public int tileSize = 16; // 16 x 16 tile
	final public int maxScreenCol = 50;
	final public int maxScreenRow = 50;
	final public int screenWidth = tileSize * maxScreenCol; 
	final public int screenHeight = tileSize * maxScreenRow; 
	
	// FPS
	final int FPS = 60;
	
	Thread gameThread;
	public JButton[][] grid = new JButton[maxScreenCol][maxScreenRow];
	public boolean[][] cells = new boolean[maxScreenCol][maxScreenRow];
	public JButton startButton = new JButton(), pauseButton = new JButton(), restartButton = new JButton();
	
	public JPanel allCells = new JPanel();
	public JPanel controlButtons = new JPanel();
	boolean pause = false;
	
	public GamePanel() {
		
		setPreferredSize(new Dimension(screenWidth, screenHeight));
		setBackground(Color.black);
		setDoubleBuffered(true); // lets drawing be used in buffer, helps with performance
		setFocusable(true);
		
		// Create and display the starting grid scene, along with the three buttons
		setLayout(new BorderLayout());
		allCells.setLayout(new GridLayout(50, 50));
		add(allCells, BorderLayout.CENTER);
		
		grid();
		
		// The 3 buttons
		controlButtons(startButton, pauseButton, restartButton);
		
		startButton.setText("Start");
		startButton.setForeground(Color.white);
		startButton.setBackground(Color.black);
		
		pauseButton.setText("Pause");
		pauseButton.setForeground(Color.white);
		pauseButton.setBackground(Color.black);
		
		restartButton.setText("Restart");
		restartButton.setForeground(Color.white);
		restartButton.setBackground(Color.black);
		
		controlButtons.add(startButton);
		controlButtons.add(pauseButton);
		controlButtons.add(restartButton);
		
		controlButtons.setLayout(new GridLayout(1, 3));
		add(controlButtons, BorderLayout.PAGE_END);

		//start();
	}
	
	public void grid() {
		// Since cells is already initialized,
		// Run through cells and assign each 
		for(int i = 0; i < maxScreenRow; i++) {
			for(int j = 0; j < maxScreenCol; j++) {
				grid[i][j] = new JButton();
				cells[i][j] = false;
				grid[i][j].setBackground(Color.black);
				grid[i][j].setBorder(BorderFactory.createLineBorder(Color.black));
				initializeCell(grid[i][j], i, j);
				allCells.add(grid[i][j]);
			}
		}
	}
	
	public void initializeCell(JButton b, int i, int j) {
		b.setAction(new AbstractAction() {

			@Override
			public void actionPerformed(ActionEvent e) {
				// Initialize Cell
				if(!cells[i][j]) {
					cells[i][j] = true;
					b.setBackground(Color.white);
				}
				else {
					cells[i][j] = false;
					b.setBackground(Color.black);
				}
			}
		});
	}
	
	public void controlButtons(JButton a, JButton b, JButton c) {
		a.setAction(new AbstractAction() {

			@Override
			public void actionPerformed(ActionEvent e) {
				startGameThread();
			}
		});
		
		b.setAction(new AbstractAction() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if(!pause) pause = true;
				else pause = false;
			}
		});
		
		c.setAction(new AbstractAction() {

			@Override
			public void actionPerformed(ActionEvent e) {
				gameThread.interrupt();
				grid();
				startGameThread();
			}
		});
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
		
		
		while(gameThread != null && !gameThread.isInterrupted()) {
			
			currentTime = System.nanoTime();
			
			delta += (currentTime - lastTime) / drawInterval;
			
			lastTime = currentTime;
			
			if(delta >= 1 && !pause) {
				update();
				
				repaint();
				
				delta--;
			}
			
		}
	}
	
	public void update() {					// Keep track of cell's positions from array.
											// If a position is clicked, update that cell's info.
		//if() 
		//	cells[x][y].update();
	}
	
	public void paintComponent(Graphics g) {
		
		super.paintComponent(g);
		
		Graphics2D g2 = (Graphics2D)g;
		
		//tileM.draw(g2);
		
		
		g2.dispose();
		
	}
}