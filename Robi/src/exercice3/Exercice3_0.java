package exercice3;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;

import graphicLayer.GRect;
import graphicLayer.GSpace;
import stree.parser.SNode;
import stree.parser.SParser;
import tools.Tools;

public class Exercice3_0 {
	// cree un espace graphique nommé "Exercice 3"
	GSpace space = new GSpace("Exercice 3", new Dimension(200, 100));
	// crée un rectangle graphique appelé "robi"
	GRect robi = new GRect();
	String script = "" + "   (space setColor black) " + "   (robi setColor yellow)" + "   (space sleep 1000)"
			+ "   (space setColor white)\n" + "   (space sleep 1000)" + "        (robi setColor red) \n"
			+ "   (space sleep 1000)" + "        (robi translate 100 0)\n" + "        (space sleep 1000)\n"
			+ "        (robi translate 0 50)\n" + "        (space sleep 1000)\n" + "        (robi translate -100 0)\n"
			+ "        (space sleep 1000)\n" + "        (robi translate 0 -40)";

	public Exercice3_0() {
		space.addElement(robi); // ajoute le rectangle "robi" dans l’espace graphique
		space.open(); // ouvre la fenêtre graphique
		this.runScript(); // lance l’exécution du script
	}

	private void runScript() {
		SParser<SNode> parser = new SParser<>(); // création du parseur S-Expression
		List<SNode> rootNodes = null; // initialisation de la liste de nœuds
		try {
			rootNodes = parser.parse(script); // parse le script et renvoie une liste de nœuds
		} catch (IOException e) {
			e.printStackTrace(); // en cas d’erreur de parsing affiche la stack trace
		}
		Iterator<SNode> itor = rootNodes.iterator();
		while (itor.hasNext()) {
			this.run(itor.next()); // exécute chaque instruction une par une
		}
	}
	// méthode pour exécuter une commande à partir d'un nœud

	private void run(SNode expr) {
		Command cmd = getCommandFromExpr(expr); // récupère la commande correspondant à l'expression

		if (cmd == null)
			throw new Error("erreur dans la commande : " + expr); // si la commande est inconnue alors erreur
		cmd.run(); // exécute la commande
	}

	// méthode qui convertit une S-Expression en commande exécutable
	Command getCommandFromExpr(SNode expr) {
		if (expr.size() < 2)
			return null; // une commande doit au moins avoir un sujet et une action

		String target = expr.get(0).contents(); // cad robi
		String action = expr.get(1).contents(); // cad setolor
		// commande pour changer la couleur de l'espace

		if (target.equals("space") && action.equals("setColor")) {
			if (expr.size() < 3)
				return null; // vérifie qu'il y a un paramètre couleur
			String colorName = expr.get(2).contents();
			Color color = Tools.getColorByName(colorName); // convertit le nom en objet Color
			return new SpaceChangeColor(color); // retourne la commande correspondante
		}
		// commande pour changer la couleur de robi
		if (target.equals("robi") && action.equals("setColor")) {
			if (expr.size() < 3)
				return null;
			String colorName = expr.get(2).contents();
			Color color = Tools.getColorByName(colorName);
			return new RobiChangeColor(color); // changement de la couleur
		}

		if (target.equals("robi") && action.equals("translate")) {
			if (expr.size() < 4)
				return null; // vérifie qu'il y a 2 paramètres (dx, dy)
			try {
				int dx = Integer.parseInt(expr.get(2).contents());
				int dy = Integer.parseInt(expr.get(3).contents());
				return new RobiTranslate(dx, dy); // déplacement du rectangle
			} catch (NumberFormatException e) {
				System.err.println("Erreur : translate attend deux nombres entiers.");
				return null;
			}
		}
		// vérifie si la commande est sleep sur space
		if (target.equals("space") && action.equals("sleep")) {
			// vérifie qu'il y a bien un paramètre (la durée)

			if (expr.size() < 3)
				return null;
			try {
				// récupère et convertit le paramètre durée en entier
				int duration = Integer.parseInt(expr.get(2).contents());
				// crée et retourne une nouvelle commande Sleep avec la durée
				return new SleepCommand(duration);
			} catch (NumberFormatException e) {
				System.err.println("Erreur : sleep attend un nombre entier.");
				return null;
			}
		}

		return null;
	}

	public static void main(String[] args) {
		// crée une nouvelle instance de Exercice3
		new Exercice3_0();
	}

	public interface Command {
		abstract public void run();
	}

	public class SpaceChangeColor implements Command {
		// variable stockant la nouvelle couleur

		private Color newColor;

		/**
		 * Constructeur prenant la nouvelle couleur en paramètre
		 * 
		 * @param newColor
		 */
		public SpaceChangeColor(Color newColor) {

			this.newColor = newColor;
		}

		@Override
		// applique la nouvelle couleur à l'espace

		public void run() {
			space.setColor(newColor);
		}
	}

	public class RobiChangeColor implements Command {

		private Color newColor;

		public RobiChangeColor(Color newColor) {

			this.newColor = newColor;
		}

		@Override
		public void run() {
			// applique la nouvelle couleur à robi

			robi.setColor(newColor);
		}
	}

	public class RobiTranslate implements Command {

		private int dx, dy;

		// constructeur prenant les valeurs de déplacement
		public RobiTranslate(int dx, int dy) {
			this.dx = dx;
			this.dy = dy;
		}

		@Override
		public void run() {
			// crée un Point avec les valeurs de déplacement

			Point p = new Point(dx, dy);
			// applique le déplacement à robi

			robi.translate(p);
		}
	}

	public class SleepCommand implements Command {
		// variable stockant la durée de la pause en ms

		int delay;
		// constructeur prenant la durée en paramètre

		public SleepCommand(int delay) {
			this.delay = delay;
		}

		@Override
		public void run() {
			try {
				// met en pause le thread pour la durée spécifiée
				Thread.sleep(delay);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}
}