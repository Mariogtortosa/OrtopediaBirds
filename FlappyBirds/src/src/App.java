package src;
import javax.swing.*;


public class App {
	public static void main(String[] args) throws Exception {
		int boardWidth = 360;
		int boardHeight = 640;
		
		JFrame frame = new JFrame("Nada Brilla: El Juego");
		frame.setVisible(true);
		frame.setSize(boardWidth, boardHeight);
		frame.setLocationRelativeTo(null);
		frame.setResizable(false);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		FlappyBirds flappyBird = new FlappyBirds();
		frame.add(flappyBird);
		frame.pack(); //Hace que el alto y el ancho NO cuente la barra de título
		flappyBird.requestFocus();
		frame.setVisible(true);
		
		
	}
}
