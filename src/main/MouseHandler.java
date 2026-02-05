package main;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

public class MouseHandler implements MouseMotionListener, MouseListener {
	static int r, c;
	int size = 40;
	int scale = 20;

	@Override
	public void mouseDragged(MouseEvent e) {
		c = (e.getX() / scale);
		
		r = (e.getY() / scale) - 1;
	}

	@Override
	public void mouseMoved(MouseEvent e) {
	}

	@Override
	public void mouseClicked(MouseEvent e) {
		c = (e.getX() / scale);
		
		r = (e.getY() / scale) - 1;
		
	}

	@Override
	public void mousePressed(MouseEvent e) {
	}

	@Override
	public void mouseReleased(MouseEvent e) {
	}

	@Override
	public void mouseEntered(MouseEvent e) {
	}

	@Override
	public void mouseExited(MouseEvent e) {
	}
}
