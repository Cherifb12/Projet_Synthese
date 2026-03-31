package exercice2;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import tools.Tools;
import graphicLayer.GRect;
import graphicLayer.GSpace;
import stree.parser.SNode;
import stree.parser.SParser;

/**
 * Une classe qui exécute un script pré-défini pour manipuler une fenêtre
 * graphique et un rectangle. Le script change les couleurs de l'espace et du
 * rectangle, déplace le rectangle et introduit des pauses.
 * 
 */
public class Exercice2_1_0 {

	/**
	 * L'espace graphique où le rectangle est affiché, initialisé à 200x100 pixels.
	 */
	GSpace space = new GSpace("Exercice 2_1", new Dimension(200, 100));

	/** Le rectangle graphique manipulé par le script. */
	GRect robi = new GRect();

	/**
	 * Script contenant les commandes à exécuter. Exemple : change la couleur de
	 * l'espace en blanc, celle de robi en rouge, déplace robi et ajoute des pauses.
	 */
	String script = "(space setColor white) (robi setColor red) " + "(robi translate 10 0) (space sleep 100) "
			+ "(robi translate 0 10) (space sleep 100) " + "(robi translate -10 0) (space sleep 100) "
			+ "(robi translate 0 -10)";

	/**
	 * Constructeur de la classe Exercice2_1_0. Initialise l'espace graphique,
	 * ajoute le rectangle, ouvre la fenêtre et exécute le script.
	 */
	public Exercice2_1_0() {
		space.addElement(robi); // Ajoute le rectangle à l'espace graphique
		space.open();
		this.runScript(); // Exécute le script défini
	}

	/**
	 * Analyse et exécute le script ligne par ligne. Utilise un parseur pour
	 * transformer le script en une liste de nœuds SNode, puis les exécute.
	 */
	private void runScript() {
		SParser<SNode> parser = new SParser<>(); // Parseur pour analyser le script
		List<SNode> rootNodes = null; // Liste des nœuds racine du script
		try {
			rootNodes = parser.parse(script); // Analyse le script en une liste de SNode
		} catch (IOException e) {
			e.printStackTrace();
		}
		Iterator<SNode> itor = rootNodes.iterator(); // Itérateur pour parcourir les nœuds
		while (itor.hasNext()) {
			this.run(itor.next()); // Exécute chaque commande du script
		}
	}

	/**
	 * Exécute une commande spécifique du script. Gère les actions comme changer la
	 * couleur, déplacer le rectangle ou faire une pause.
	 * 
	 * @param expr Le nœud SNode représentant une commande du script (ex. "(robi
	 *             setColor red)")
	 */
	private void run(SNode expr) {
		if (!expr.isLeaf()) { // Vérifie que le nœud n’est pas une feuille (contient une commande)
			String objet = expr.get(0).contents();
			String action = expr.get(1).contents();
			String valeur = expr.get(2).contents();
			Color couleur;
			couleur = Tools.getColorByName(valeur);

			// Gestion de l’action "setColor"
			if (action.equals("setColor") && expr.size() >= 3) {
				if (couleur == null) {
					System.err.println("Erreur : Couleur '" + valeur + "' inconnue.");
					return;
				}
				if (objet.equals("space")) {
					space.setColor(couleur); // Applique la couleur à l’espace
				} else if (objet.equals("robi")) {
					robi.setColor(couleur); // Applique la couleur au rectangle
				}
			}

			// Gestion de l’action "translate"
			else if (action.equals("translate") && expr.size() >= 4) {
				try {
					int dx = Integer.parseInt(expr.get(2).contents()); // Déplacement en x
					int dy = Integer.parseInt(expr.get(3).contents()); // Déplacement en y
					Point gap = new Point(dx, dy); // Crée un point pour le déplacement
					if (objet.equals("robi")) {
						robi.translate(gap); // Déplace le rectangle
					}
				} catch (NumberFormatException | IndexOutOfBoundsException e) {
					System.err.println("Erreur : translate attend un point.");

				}
			}

			// Gestion de l’action "sleep"
			else if (action.equals("sleep") && expr.size() >= 3) {
				try {
					int mll = Integer.parseInt(expr.get(2).contents());
					Tools.sleep(mll);
				} catch (NumberFormatException e) {
					System.err.println("Erreur : sleep attend un entier.");

				}
			}
		}
	}

	/**
	 * Point d’entrée principal du programme. Crée une instance de Exercice2_1_0
	 * pour lancer l’exécution du script.
	 * 
	 * @param args Arguments de la ligne de commande (non utilisés ici).
	 */
	public static void main(String[] args) {
		new Exercice2_1_0();
	}

}