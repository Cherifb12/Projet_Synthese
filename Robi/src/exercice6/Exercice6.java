package exercice6;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import graphicLayer.*;
import stree.parser.SNode;
import stree.parser.SParser;
import tools.Tools;

/**
 * Classe principale pour l'exercice 6 - Interpréteur de scripts graphiques
 * avancé Permet la création et manipulation d'éléments graphiques via des
 * scripts
 */
public class Exercice6 {
	// Mode interactif (true) ou scripté (false)
	private boolean interactiveMode = false;
	// Environnement global stockant toutes les références
	private Environment globalEnv;

	/**
	 * Commande pour ajouter un élément à un conteneur
	 */
	class AddElement implements Command {
		private Environment env;

		public AddElement(Environment env) {
			this.env = env;
		}

		@Override
		public Reference run(Reference receiver, SNode method) {
			// Vérifie que le receiver est bien un conteneur
			if (!(receiver.getReceiver() instanceof GContainer)) {
				throw new RuntimeException("Cible non valide : ce n'est pas un conteneur.");
			}

			// Récupère le nom et la définition de l'élément à ajouter
			String name = method.get(2).contents();
			SNode elementExpr = method.get(3);

			// Crée la référence du nouvel élément
			Reference childRef = new Interpreter(env).compute(elementExpr);
			if (childRef == null || !(childRef.getReceiver() instanceof GElement)) {
				System.err.println("Erreur : l'élément créé est invalide.");
				return null;
			}

			// Ajoute l'élément au conteneur
			GContainer container = (GContainer) receiver.getReceiver();
			GElement element = (GElement) childRef.getReceiver();

			// Supprime l'ancien élément si existe déjà
			Reference oldChild = receiver.getChild(name);
			if (oldChild != null && oldChild.getReceiver() instanceof GElement) {
				container.removeElement((GElement) oldChild.getReceiver());
				System.out.println("Ancien élément " + name + " supprimé.");
			}

			// Ajoute le nouvel élément
			container.addElement(element);
			element.translate(new Point(0, 0));
			env.addReference(name, childRef);
			receiver.addChild(name, childRef);

			// Ajoute les commandes de base à l'élément
			childRef.addCommand("add", new AddElement(env));
			childRef.addCommand("setColor", new SetColor());
			childRef.addCommand("translate", new Translate());
			childRef.addCommand("setDim", new SetDim());

			// Si c'est un conteneur, ajoute la commande pour les scripts
			if (element instanceof GContainer) {
				childRef.addCommand("addScript", new AddScript());
			}

			element.repaint();
			container.repaint();
			System.out.println("Élément " + name + " ajouté et rendu.");

			return receiver;
		}
	}

	/**
	 * Commande pour ajouter un script à un élément
	 */
	class AddScript implements Command {
		@Override
		public Reference run(Reference receiver, SNode method) {
			String scriptName = method.get(2).contents();
			SNode scriptBody = method.get(3);

			// Debug: affiche le script brut
			System.out.println("Script brut : " + scriptBody.toString());
			System.out.println("Taille de scriptBody : " + scriptBody.size());
			for (int i = 0; i < scriptBody.size(); i++) {
				System.out.println("scriptBody[" + i + "] : " + scriptBody.get(i).toString());
			}

			receiver.addScript(scriptName, scriptBody);
			System.out.println("Script '" + scriptName + "' ajouté à la référence.");
			return receiver;
		}
	}

	/**
	 * Commande pour vider un conteneur
	 */
	class Clear implements Command {
		@Override
		public Reference run(Reference receiver, SNode method) {
			if (receiver.getReceiver() instanceof GSpace) {
				GSpace space = (GSpace) receiver.getReceiver();
				space.clear(); // Vider tous les éléments
				space.repaint(); // Forcer le rendu
				return receiver;
			}
			throw new RuntimeException("Clear ne peut être appelé que sur un GSpace");
		}
	}

	/**
	 * Fabrique d'éléments graphiques génériques
	 */
	class NewElement implements Command {
		@Override
		public Reference run(Reference reference, SNode method) {
			try {
				// Crée une nouvelle instance de l'élément via réflexion
				@SuppressWarnings("unchecked")
				GElement e = ((Class<GElement>) reference.getReceiver()).getDeclaredConstructor().newInstance();
				// Crée la référence avec l'environnement parent
				Reference ref = new Reference(e, reference.getEnvironment());
				// Ajoute les commandes de base
				ref.addCommand("setColor", new SetColor());
				ref.addCommand("translate", new Translate());
				ref.addCommand("setDim", new SetDim());
				return ref;
			} catch (Exception e) {
				e.printStackTrace();
				return null;
			}
		}
	}

	/**
	 * Fabrique spécialisée pour les images
	 */
	class NewImage implements Command {
		@Override
		public Reference run(Reference reference, SNode method) {
			try {
				String filename = method.get(2).contents();
				System.out.println("Chargement de l'image depuis : " + filename);
				// Charge l'image depuis le fichier
				Image imageInstance = Toolkit.getDefaultToolkit().createImage(filename);
				if (imageInstance == null) {
					System.err.println("Erreur : Image non chargée !");
					return null;
				}
				// Crée l'élément graphique
				GImage gImage = new GImage(imageInstance);
				gImage.translate(new Point(10, 10)); // Position initiale
				// Crée la référence avec commandes
				Reference ref = new Reference(gImage, reference.getEnvironment());
				ref.addCommand("translate", new Translate());
				ref.addCommand("setColor", new SetColor());
				ref.addCommand("setDim", new SetDim());
				gImage.repaint();
				return ref;
			} catch (Exception e) {
				System.err.println("Erreur : Fichier image non trouvé ! " + e.getMessage());
				e.printStackTrace();
				return null;
			}
		}
	}

	/**
	 * Fabrique spécialisée pour les textes
	 */
	class NewString implements Command {
		@Override
		public Reference run(Reference reference, SNode method) {
			String text = method.get(2).contents();
			GString e = new GString(text);
			Reference ref = new Reference(e);
			// Ajoute les commandes de base
			ref.addCommand("setColor", new SetColor());
			ref.addCommand("translate", new Translate());
			return ref;
		}
	}

	/**
	 * Commande pour changer la couleur d'un élément
	 */
	class SetColor implements Command {
		@Override
		public Reference run(Reference receiver, SNode method) {
			try {
				Color couleur = Tools.getColorByName(method.get(2).contents());
				if (receiver.getReceiver() instanceof GElement) {
					((GElement) receiver.getReceiver()).setColor(couleur);
					if (receiver.getReceiver() instanceof GContainer) {
						((GContainer) receiver.getReceiver()).repaint();
					}
				}
			} catch (Exception e) {
				System.err.println("Erreur dans SetColor : " + e.getMessage());
			}
			return null;
		}
	}

	/**
	 * Commande pour modifier les dimensions d'un élément
	 */
	class SetDim implements Command {
		@Override
		public Reference run(Reference receiver, SNode method) {
			try {
				int width = Integer.parseInt(method.get(2).contents());
				int height = Integer.parseInt(method.get(3).contents());
				Dimension newSize = new Dimension(width, height);

				if (receiver.getReceiver() instanceof GBounded) {
					((GBounded) receiver.getReceiver()).setDimension(newSize);
					if (receiver.getReceiver() instanceof GElement) {
						((GElement) receiver.getReceiver()).repaint();
					}
				} else if (receiver.getReceiver() instanceof GSpace) {
					((GSpace) receiver.getReceiver()).changeWindowSize(newSize);
				}
				if (receiver.getReceiver() instanceof GContainer) {
					((GContainer) receiver.getReceiver()).repaint();
				}
				return receiver;
			} catch (Exception e) {
				throw new RuntimeException("Erreur dans SetDim: " + e.getMessage(), e);
			}
		}
	}

	/**
	 * Commande pour mettre en pause l'exécution
	 */
	class Sleep implements Command {
		@Override
		public Reference run(Reference receiver, SNode method) {
			try {
				int duration = Integer.parseInt(method.get(2).contents());
				Thread.sleep(duration);
			} catch (Exception e) {
				System.err.println("Erreur lors du sleep : " + e.getMessage());
			}
			return null;
		}
	}

	/**
	 * Commande pour déplacer un élément
	 */
	class Translate implements Command {
		@Override
		public Reference run(Reference receiver, SNode method) {
			try {
				int dx = Integer.parseInt(method.get(2).contents());
				int dy = Integer.parseInt(method.get(3).contents());

				if (receiver.getReceiver() instanceof GElement) {
					((GElement) receiver.getReceiver()).translate(new Point(dx, dy));
					if (receiver.getReceiver() instanceof GContainer) {
						((GContainer) receiver.getReceiver()).repaint();
					}
				}
			} catch (Exception e) {
				System.err.println("Erreur dans Translate : " + e.getMessage());
			}
			return null;
		}
	}

	/**
	 * Constructeur principal
	 * 
	 * @param interactiveMode true pour le mode interactif, false pour le mode
	 *                        script
	 */
	public Exercice6(boolean interactiveMode) {
		this.interactiveMode = interactiveMode;
		// Crée l'espace graphique principal
		GSpace space = new GSpace("Exercice 6", new Dimension(200, 100));
		space.open();
		globalEnv = new Environment();

		// Crée les références pour les types d'objets
		Reference spaceRef = new Reference(space, globalEnv);
		Reference rectClassRef = new Reference(GRect.class, globalEnv);
		Reference ovalClassRef = new Reference(GOval.class, globalEnv);
		Reference imageClassRef = new Reference(GImage.class, globalEnv);
		Reference stringClassRef = new Reference(GString.class, globalEnv);

		// Configure les commandes pour l'espace
		spaceRef.addCommand("setColor", new SetColor());
		spaceRef.addCommand("sleep", new Sleep());
		spaceRef.addCommand("translate", new Translate());
		spaceRef.addCommand("setDim", new SetDim());
		spaceRef.addCommand("add", new AddElement(globalEnv));
		spaceRef.addCommand("addScript", new AddScript());
		spaceRef.addCommand("clear", new Clear());

		// Configure les constructeurs pour chaque type
		rectClassRef.addCommand("new", new NewElement());
		ovalClassRef.addCommand("new", new NewElement());
		imageClassRef.addCommand("new", new NewImage());
		stringClassRef.addCommand("new", new NewString());

		// Enregistre les références dans l'environnement
		globalEnv.addReference("space", spaceRef);
		globalEnv.addReference("Rect", rectClassRef);
		globalEnv.addReference("Oval", ovalClassRef);
		globalEnv.addReference("Image", imageClassRef);
		globalEnv.addReference("Label", stringClassRef);

		// Lance la boucle principale si en mode interactif
		this.mainLoop();
	}

	/**
	 * Boucle principale d'interaction
	 */
	private void mainLoop() {
		if (!interactiveMode) {
			return;
		}
		while (true) {
			System.out.print("> ");
			String input = Tools.readKeyboard();
			SParser<SNode> parser = new SParser<>();
			List<SNode> compiled = null;
			try {
				compiled = parser.parse(input);
			} catch (IOException e) {
				e.printStackTrace();
			}
			Iterator<SNode> itor = compiled.iterator();
			while (itor.hasNext()) {
				new Interpreter(globalEnv).compute(itor.next());
			}
		}
	}

	public static void main(String[] args) {
		new Exercice6(true);
	}
}