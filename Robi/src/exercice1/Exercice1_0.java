package exercice1;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.Color;
import graphicLayer.GRect;
import graphicLayer.GSpace;
import java.util.Random;
import javax.swing.plaf.ComponentInputMapUIResource;

/**
 * Une classe qui crée une animation simple où un rectangle se déplace dans une
 * fenêtre graphique. Le rectangle change de direction lorsqu'il atteint les
 * bordures de la fenêtre et démarre avec une couleur aléatoire.
 */
public class Exercice1_0 {
	/**
	 * L'espace graphique où le rectangle est affiché, initialisé à 200x150 pixels.
	 */
	GSpace space = new GSpace("Exercice 1", new Dimension(200, 150));

	/** Le rectangle graphique qui se déplace dans l'espace. */
	GRect robi = new GRect();

	/**
	 * Générateur de nombres aléatoires utilisé pour définir la couleur initiale du
	 * rectangle.
	 */
	Random random = new Random();

	int direction = 0;

	/**
	 * Constructeur de la classe Exercice1_0. Initialise l'espace graphique, ajoute
	 * le rectangle, ouvre la fenêtre et lance l'animation.
	 */
	public Exercice1_0() {
		space.addElement(robi);
		space.open();

		animate();
	}

	/**
	 * Déplace le rectangle dans l'espace graphique en fonction de la direction
	 * actuelle. Change la direction lorsqu'une bordure est atteinte.
	 */
	private void moveRobi() {
		int longueur = space.getWidth();
		int hauteur = space.getHeight();
		Point position = robi.getPosition();
		Rectangle bounds = robi.getBounds();

		switch (direction) {
		case 0: // Déplacement vers la droite
			if (position.x + bounds.width < longueur) {
				robi.setPosition(new Point(position.x + 10, position.y));
			} else {
				direction = 1;
			}
			break;
		case 1: // Déplacement vers le bas
			if (position.y + bounds.height < hauteur) {
				robi.setPosition(new Point(position.x, position.y + 10));
			} else {
				direction = 2;
			}
			break;
		case 2: // Déplacement vers la gauche
			if (position.x > 0) {
				robi.setPosition(new Point(position.x - 10, position.y));
			} else {
				direction = 3;
			}
			break;
		case 3: // Déplacement vers le haut
			if (position.y > 0) {
				robi.setPosition(new Point(position.x, position.y - 10));
			} else {
				direction = 0;
			}
			break;
		}
	}

	/**
	 * Change la couleur du rectangle en une couleur RGB aléatoire.
	 */
	private void changeColor() {
		int r = random.nextInt(256);
		int g = random.nextInt(256);
		int b = random.nextInt(256);
		robi.setColor(new Color(r, g, b));

	}

	/**
	 * Lance l'animation du rectangle dans un thread séparé. Change la couleur
	 * initiale, puis déplace le rectangle en continu avec une pause de 100 ms entre
	 * chaque mouvement.
	 */
	private void animate() {
		changeColor();
		new Thread(() -> {
			while (true) {

				moveRobi();
				try {
					Thread.sleep(100); // Pause de 100 ms pour contrôler la vitesse
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		}).start();
	}

	/**
	 * Point d'entrée principal du programme. Crée une instance de Exercice1_0 pour
	 * lancer l'animation.
	 * 
	 * @param args Arguments de la ligne de commande (non utilisés ici).
	 */
	public static void main(String[] args) {
		new Exercice1_0(); // lance l'animation
	}

}