package main;

import java.awt.image.BufferedImage;

public class Cell {
	
	public int x, y;				// Top left positions of a cell
	boolean alive;					// If the cell is active or not
	public BufferedImage image;		// image will change from white with black outline <- alive
									// or to just black <- dead
	
	public Cell() {
		alive = false;
		//image = ;					// Make image the black box
	}
	
	public void start() {
		//if() {						// If cell's position is clicked, then set alive to true
			
		// alive = true;
		// 
		//}
		
	}
	
	
	public void update() {			// Update according to game rules
		if(alive) {
			alive = false;
			//image = ;				// Black box
		} else {
			alive = true;
			//image = ;				// White box
		}
	}
}
