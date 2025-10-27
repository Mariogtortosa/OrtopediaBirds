package src;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Random;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;



public class FlappyBirds extends JPanel implements ActionListener, KeyListener{
	int boardWidth = 360;
	int boardHeight = 640;
	
	//IMAGENES
	Image backgroundImg;
	Image birdImg;
	Image topPipeImg;
	Image bottomPipeImg;
	
	//PERSONAJE
	int birdX = boardWidth/8;
	int birdY = boardHeight/2;
	int birdWidth = 24*2;
	int birdHeight = 34*2;
	
	class Bird {
		int x = birdX;
		int y = birdY;
		int width = birdWidth;
		int height = birdHeight;
		Image img;
		
		Bird (Image img){
			this.img = img;
			
		}
		
	}
	
	//TUBOS
	int pipeX = boardWidth;
	int pipeY = 0;
	int pipeWidth = 64;
	int pipeHeight = 512;
	
	class Tubo {

		
		int x = pipeX;
		int y = pipeY;
		int width = pipeWidth;
		int height = pipeHeight;
		Image img;
		boolean passed = false;
		
		Tubo(Image img){
			this.img = img;
			
		}
	}
	
	
	//MUSICA 
	class Musica {
		public String source;
		public Clip clip;
		
		public void iniciaMusica(String source) {
			this.source = source;
			try {
				File audioFile = new File(source);
				
				AudioInputStream audioInput = AudioSystem.getAudioInputStream(audioFile);
				
				this.clip = AudioSystem.getClip();
				clip.open(audioInput);
				//clip.loop(Clip.LOOP_CONTINUOUSLY);
				clip.start();
					
					
				
				
				
				
			} catch (Exception e) {
				// TODO: handle exception
			}
		}
		
		public void iniciaMusicaBucle(String source) {
			this.source = source;
			try {
				File audioFile = new File(source);
				
				AudioInputStream audioInput = AudioSystem.getAudioInputStream(audioFile);
				
				this.clip = AudioSystem.getClip();
				clip.open(audioInput);
				clip.loop(Clip.LOOP_CONTINUOUSLY);
				clip.start();
					
					
				
				
				
				
			} catch (Exception e) {
				// TODO: handle exception
			}
		}
		
		public void pararMusica() {
			clip.close();
		}
	}
	

	
	
	//Lógica del juego
	
	Bird bird;
	int velocidadX = -4;
	int velocidadY = 0;
	int gravedad = 1;
	
	
	ArrayList<Tubo> tubos;
	Random random = new Random();
	
	
	
	
	Timer gameLoop;
	Timer colocarTubosTimer;
	
	boolean gameOver = false;
	
	double score = 0;
	
	
	Musica musica = new Musica();
	Musica tos = new Musica();
	
	
	
	FlappyBirds() {
		setPreferredSize(new Dimension(boardWidth, boardHeight));
		//setBackground(Color.blue);
		setFocusable(true);
		addKeyListener(this);
		
		//cargamos las imagenes
		backgroundImg = new ImageIcon("src/src/terra.png").getImage();
		birdImg = new ImageIcon("src/src/corvo.png").getImage();
		topPipeImg = new ImageIcon("src/src/piti.png").getImage();
		bottomPipeImg = new ImageIcon("src/src/piti.png").getImage();
		
		//pájaro
		bird = new Bird(birdImg);
		tubos = new ArrayList<Tubo>();
		
		
		//timer del juego		
		colocarTubosTimer = new Timer (1500, new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				colocarTubos();
				
			}
		});
		
		gameLoop = new Timer(1000/60, this);
		gameLoop.start();
		colocarTubosTimer.start();
		
		musica.iniciaMusicaBucle("src/src/Perdedor8bits.wav");
		
		
	}
	
	public void colocarTubos() {
		int tuboRandomY = (int) (pipeY - pipeHeight/4 - Math.random()*(pipeHeight/2));
		int espacioSeparacion = (boardHeight/4)+15;
				
				
		Tubo tuboArriba = new Tubo(topPipeImg);
		tuboArriba.y = tuboRandomY;
		tubos.add(tuboArriba);
		
		Tubo tuboAbajo = new Tubo(bottomPipeImg);
		tuboAbajo.y = tuboArriba.y + pipeHeight + espacioSeparacion;
		tubos.add(tuboAbajo);
	}
	
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		draw(g);
	}
	
	public void draw(Graphics g) {
		
		//background
		g.drawImage(backgroundImg, 0, 0, boardWidth, boardHeight, null);
		
		//bird
		g.drawImage(bird.img, bird.x, bird.y, bird.width, bird.height, null);
		
		for (int i = 0; i < tubos.size(); i++) {
			Tubo tubo = tubos.get(i);
			g.drawImage(tubo.img, tubo.x, tubo.y, tubo.width, tubo.height, null);
		}
		
		//marcador
		g.setColor(Color.white);
		g.setFont(new Font("Arial", Font.PLAIN, 28));
		if (gameOver) {
			g.drawString("Eterno Perdedor " + String.valueOf((int) score), 10, 45);
		} else {
			g.drawString("Pitis fumados: " + String.valueOf((int) score), 10, 45);
		}
	}

	public void move() {
		//corvo
		velocidadY += gravedad;
		bird.y += velocidadY;
		bird.y = Math.max(bird.y, 0);
		
		//tubos
		for (int i = 0; i < tubos.size(); i++) {
			Tubo tubo = tubos.get(i);
			tubo.x += velocidadX;
			
			if (!tubo.passed && bird.x > tubo.x + tubo.width) {
				tubo.passed = true;
				score += 0.5;
			}
			
			if(colision(bird, tubo)) {
				gameOver = true;
			}
		}
		
		if(bird.y > boardHeight) {
			gameOver =true;
			
		}
	}
	
	
	
	@Override
	public void actionPerformed(ActionEvent e) {
		move();
		repaint();
		
		
		if (gameOver) {
			gameLoop.stop();
			colocarTubosTimer.stop();
			musica.pararMusica();
			tos.iniciaMusica("src/src/tos.wav");
			
		
			
			
			
		}
	}
	
	public boolean colision (Bird a, Tubo b) {
		
		return a.x < b.x + b.width &&
			   a.x + a.width > b.x &&
			   a.y < b.y + b.height &&
			   a.y + a.height > b.y;
	}
	
	@Override
	public void keyPressed(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_SPACE) {
			velocidadY = -9;
			if(gameOver) {
				
				
				//resetear el juego
				bird.y = birdY;
				velocidadY = 0;
				tubos.clear();
				score = 0;
				gameOver = false;
				gameLoop.start();
				colocarTubosTimer.start();
				musica.iniciaMusica("src/src/Perdedor8bits.wav");
				
			}
		}
	}

	@Override
	public void keyTyped(KeyEvent e) {
		
	}

	@Override
	public void keyReleased(KeyEvent e) {
		
	}
}
