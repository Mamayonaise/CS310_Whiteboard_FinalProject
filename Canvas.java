import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;
import java.io.*;

public class Canvas extends JPanel{

	private List<int[]> lines = new ArrayList<>();
	private int lastXPos, lastYPos;
	private PrintWriter out; //used to message the server
	
	
	public Canvas() {
		//Background Color: Beige (Antique White)
		setBackground(new Color(250, 235, 215));
		DrawingDetector listener = new DrawingDetector();
        addMouseListener(listener);
        addMouseMotionListener(listener);
	}
	
	public void setOut(PrintWriter out) {
		this.out = out;
	}
	
	public void addRemoteLine(int x1, int y1, int x2, int y2) { // Used so we don't have to use lines.add(...) every 
        lines.add(new int[]{x1, y1, x2, y2});					// time we want to make a line without drawing
        repaint();
    }
	
	public void clear() {
        lines.clear();
        repaint();
    }
	
	private class DrawingDetector extends MouseAdapter {
		@Override
		public void mousePressed(MouseEvent m) {
			lastXPos = m.getX();
			lastYPos = m.getY();
		}
		
		@Override
		public void mouseDragged(MouseEvent m) {
			int xPos = m.getX();
			int yPos = m.getY();
			
			lines.add(new int[] {lastXPos, lastYPos, xPos, yPos}); //a line is fixed to two different
			if (out != null) {
			    out.println("LINE " + lastXPos + " " + lastYPos + " " + xPos + " " + yPos);
			}
			
			
			lastXPos = xPos;
			lastYPos = yPos;
			repaint();
		}
	}
	
	@Override
    protected void paintComponent(Graphics g) { //paintComponent is the name of a method in JPanel. 
        super.paintComponent(g);							//I need to overwrite it to 
        g.setColor(Color.black);
        for (int[] line : lines) {
            g.drawLine(line[0], line[1], line[2], line[3]);
        }
      
    }
	

	public static void main(String[] args) {
		JFrame frame = new JFrame("Whiteboard");
		Canvas canvas = new Canvas();
		
		canvas.addRemoteLine(10, 10, 300, 10);
        canvas.addRemoteLine(10, 10, 10, 200);
		
		frame.add(canvas);
		frame.setSize(800, 500);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setVisible(true);
	}
	
}

