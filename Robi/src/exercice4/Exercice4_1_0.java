package exercice4;

import java.awt.Color;

//

//        (space setColor black)  
//        (robi setColor yellow)
//        (space sleep 2000)
//        (space setColor white)  
//        (space sleep 1000)         
//        (robi setColor red)                  
//        (space sleep 1000)
//        (robi translate 100 0)
//        (space sleep 1000)
//        (robi translate 0 50)
//        (space sleep 1000)
//        (robi translate -100 0)
//        (space sleep 1000)
//        (robi translate 0 -40) )
//

/**
 * Première implémentation de l'interpréteur avec commandes de base.
 * Démonstration des fonctionnalités fondamentales :
 * - Modification de couleur
 * - Déplacement d'objets
 * - Temporisation
 */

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

public class Exercice4_1_0 {
	// Environnement global partagé
	Environment environment = new Environment();

	public Exercice4_1_0() {
		// Initialisation de l'espace graphique
		GSpace space = new GSpace("Exercice 4", new Dimension(200, 100));
		GRect robi = new GRect();

		space.addElement(robi);
		space.open();

		// Création des références
		Reference spaceRef = new Reference(space);
		Reference robiRef = new Reference(robi);

		// Configuration des commandes pour l'espace
		spaceRef.addCommand("setColor", new Command() {

			@Override
			public Reference run(Reference receiver, SNode method) {
				Color couleur = Tools.getColorByName(method.get(2).contents());
				((GSpace) receiver.getReceiver()).setColor(couleur);
				return null;
			}
		});

		robiRef.addCommand("setColor", new Command() {

			@Override
			public Reference run(Reference receiver, SNode method) {
				Color couleur = Tools.getColorByName(method.get(2).contents());
				((GRect) receiver.getReceiver()).setColor(couleur);
				return null;
			}
		});

		spaceRef.addCommand("sleep", new Command() {
			@Override
			public Reference run(Reference receiver, SNode method) {
				try {
					int duration = Integer.parseInt(method.get(2).contents());
					Thread.sleep(duration);
				} catch (NumberFormatException | InterruptedException e) {
					e.printStackTrace();
				}
				return null;
			}
		});

		// Configuration des commandes pour robi
		robiRef.addCommand("translate", new Command() {
			@Override
			public Reference run(Reference receiver, SNode method) {
				int dx = Integer.parseInt(method.get(2).contents());
				int dy = Integer.parseInt(method.get(3).contents());

				if (receiver.getReceiver() instanceof GRect) {
					GRect rect = (GRect) receiver.getReceiver();
					Point p = new Point(dx, dy);
					rect.translate(p);
				}
				return null;
			}
		});

		// Enrigestrement des references dans l'environement par leur nom
		environment.addReference("space", spaceRef);
		environment.addReference("robi", robiRef);

		this.mainLoop();
	}

	private void mainLoop() {
		while (true) {

			System.out.print("> ");

			String input = Tools.readKeyboard();
			// creation du parser
			SParser<SNode> parser = new SParser<>();
			List<SNode> compiled = null;
			try {
				compiled = parser.parse(input);
			} catch (IOException e) {

				e.printStackTrace();
			}
			// Exécution de chaque expression
			Iterator<SNode> itor = compiled.iterator();
			while (itor.hasNext()) {
				this.run((SNode) itor.next());
			}
		}
	}

	private void run(SNode expr) {
		// quel est le nom du receiver
		String receiverName = expr.get(0).contents();
		// quel est le receiver
		Reference receiver = environment.getReferenceByName(receiverName);
		// demande au receiver d'executer la s-expression compilee
		receiver.run(expr);
	}

	public static void main(String[] args) {
		new Exercice4_1_0();
	}

}