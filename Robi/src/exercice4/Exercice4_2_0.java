package exercice4;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;

import graphicLayer.GContainer;
import graphicLayer.GElement;
import graphicLayer.GImage;
import graphicLayer.GOval;
import graphicLayer.GRect;
import graphicLayer.GSpace;
import graphicLayer.GString;
import stree.parser.SNode;
import stree.parser.SParser;
import tools.Tools;

/**
 * Classe principale pour l'exercice 4.2 - Interpréteur de script graphique
 * avancé Permet la création dynamique et la manipulation d'éléments graphiques
 * : - Rectangles (Rect) - Ovales (Oval) - Images (Image) - Textes (Label)
 */
public class Exercice4_2_0 {

	// Environnement global stockant toutes les références
	Environment environment = new Environment();

	/**
	 * Constructeur principal initialisant l'environnement graphique
	 */
	public Exercice4_2_0() {
		// Création de l'espace graphique principal
		GSpace space = new GSpace("Exercice 4", new Dimension(200, 100));
		space.open();

		// Référence vers l'espace principal
		Reference spaceRef = new Reference(space);
		spaceRef.setEnvironment(environment);

		// Références pour les types d'objets créables
		Reference rectClassRef = new Reference(GRect.class);
		Reference ovalClassRef = new Reference(GOval.class);
		Reference imageClassRef = new Reference(GImage.class);
		Reference stringClassRef = new Reference(GString.class);

		// Configuration des commandes pour l'espace principal
		spaceRef.addCommand("setColor", new Command() {
			@Override
			public Reference run(Reference receiver, SNode method) {
				Color couleur = Tools.getColorByName(method.get(2).contents());
				((GSpace) receiver.getReceiver()).setColor(couleur);
				return null;
			}
		});

		spaceRef.addCommand("sleep", new Sleep());
		spaceRef.addCommand("add", new AddElement());
		spaceRef.addCommand("del", new DelElement());

		// Configuration des constructeurs pour chaque type d'objet
		rectClassRef.addCommand("new", new NewElement());
		ovalClassRef.addCommand("new", new NewElement());
		imageClassRef.addCommand("new", new NewImage());
		stringClassRef.addCommand("new", new NewString());

		// Enregistrement des références dans l'environnement
		environment.addReference("space", spaceRef);
		environment.addReference("Rect", rectClassRef);
		environment.addReference("Oval", ovalClassRef);
		environment.addReference("Image", imageClassRef);
		environment.addReference("Label", stringClassRef);

		// Lancement de la boucle principale
		this.mainLoop();
	}

	/**
	 * Boucle principale de lecture/évaluation des commandes
	 */
	private void mainLoop() {
		while (true) {
			// Prompt
			System.out.print("> ");

			// Lecture des entrées utilisateur
			String input = Tools.readKeyboard();

			// Parsing des S-expressions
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
				new Interpreter().compute(environment, itor.next());
			}
		}
	}

	public static void main(String[] args) {
		new Exercice4_2_0();
	}
}

/**
 * Commande de modification de dimensions pour éléments graphiques
 */
class SetDim implements Command {
	@Override
	public Reference run(Reference receiver, SNode method) {
		int width = Integer.parseInt(method.get(2).contents());
		int height = Integer.parseInt(method.get(3).contents());

		if (receiver.getReceiver() instanceof GRect) {
			GRect rect = (GRect) receiver.getReceiver();
			rect.setDimension(new Dimension(width, height));
		} else if (receiver.getReceiver() instanceof GOval) {
			GOval oval = (GOval) receiver.getReceiver();
			oval.setDimension(new Dimension(width, height));
		}
		return null;
	}
}

/**
 * Fabrique de conteneurs graphiques
 */
class NewContainer implements Command {
	public Reference run(Reference reference, SNode method) {
		Reference ref = (Reference) new NewElement().run(reference, method);
		ref.addCommand("add", new AddElement());
		return ref;
	}
}

/**
 * Fabrique générique d'éléments graphiques
 */
class NewElement implements Command {
	public Reference run(Reference reference, SNode method) {
		try {
			GElement e = ((Class<GElement>) reference.getReceiver()).getDeclaredConstructor().newInstance();
			Reference ref = new Reference(e);

			// Configuration des commandes de base
			ref.addCommand("setColor", new Command() {
				@Override
				public Reference run(Reference receiver, SNode method) {
					Color couleur = Tools.getColorByName(method.get(2).contents());
					((GElement) receiver.getReceiver()).setColor(couleur);
					return null;
				}
			});

			ref.addCommand("translate", new Command() {
				@Override
				public Reference run(Reference receiver, SNode method) {
					int dx = Integer.parseInt(method.get(2).contents());
					int dy = Integer.parseInt(method.get(3).contents());

					if (receiver.getReceiver() instanceof GRect) {
						((GRect) receiver.getReceiver()).translate(new Point(dx, dy));
					} else if (receiver.getReceiver() instanceof GOval) {
						((GOval) receiver.getReceiver()).translate(new Point(dx, dy));
					}
					return null;
				}
			});

			ref.addCommand("setDim", new SetDim());
			return ref;
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		}
	}
}

/**
 * Fabrique spécialisée pour les éléments texte
 */
class NewString implements Command {
	public Reference run(Reference reference, SNode method) {
		GElement e = null;
		try {
			String text = method.get(2).contents();
			e = new GString(text);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		Reference ref = new Reference(e);

		ref.addCommand("setColor", new Command() {
			@Override
			public Reference run(Reference receiver, SNode method) {
				Color couleur = Tools.getColorByName(method.get(2).contents());
				((GElement) receiver.getReceiver()).setColor(couleur);
				return null;
			}
		});

		ref.addCommand("translate", new Command() {
			@Override
			public Reference run(Reference receiver, SNode method) {
				int dx = Integer.parseInt(method.get(2).contents());
				int dy = Integer.parseInt(method.get(3).contents());

				if (receiver.getReceiver() instanceof GString) {
					GString text = (GString) receiver.getReceiver();
					Point p = new Point(dx, dy);
					text.translate(p);
				}
				return null;
			}
		});

		return ref;
	}
}

/**
 * Fabrique spécialisée pour les éléments image
 */
class NewImage implements Command {
	public Reference run(Reference reference, SNode method) {
		try {
			String filename = method.get(2).contents();
			Image imageInstance = Toolkit.getDefaultToolkit().createImage(filename);
			GImage gImage = new GImage(imageInstance);
			Reference ref = new Reference(gImage);

			ref.addCommand("translate", new Command() {
				@Override
				public Reference run(Reference receiver, SNode method) {
					int dx = Integer.parseInt(method.get(2).contents());
					int dy = Integer.parseInt(method.get(3).contents());

					if (receiver.getReceiver() instanceof GImage) {
						GImage img = (GImage) receiver.getReceiver();
						img.translate(new java.awt.Point(dx, dy));
					}
					return null;
				}
			});
			gImage.repaint();
			return ref;
		} catch (Exception e) {
			System.err.println("Erreur : Fichier image non trouvé ou problème de chargement !");
			return null;
		}
	}
}

/**
 * Commande de temporisation
 */
class Sleep implements Command {
	@Override
	public Reference run(Reference receiver, SNode method) {
		try {
			int duration = Integer.parseInt(method.get(2).contents());
			Thread.sleep(duration);
		} catch (InterruptedException | NumberFormatException e) {
			System.err.println("Erreur lors du sleep : " + e.getMessage());
		}
		return null;
	}
}

/**
 * Commande d'ajout d'éléments à un conteneur
 */
class AddElement implements Command {
	public Reference run(Reference reference, SNode method) {
		GContainer container = (GContainer) reference.getReceiver();
		String name = method.get(2).contents();
		SNode argument = (SNode) method.get(3);

		Environment env = reference.getEnvironment();
		Reference nr = new Interpreter().compute(env, argument);

		env.addReference(name, nr);
		container.addElement((GElement) nr.getReceiver());
		container.repaint();
		return null;
	}
}

/**
 * Commande de suppression d'éléments d'un conteneur
 */
class DelElement implements Command {
	@Override
	public Reference run(Reference reference, SNode method) {
		GContainer container = (GContainer) reference.getReceiver();
		String name = method.get(2).contents();

		Environment environment = reference.getEnvironment();
		Reference elementRef = environment.getReferenceByName(name);

		if (elementRef != null && elementRef.getReceiver() instanceof GElement) {
			GElement element = (GElement) elementRef.getReceiver();
			container.removeElement(element);
			container.repaint();
			environment.removeReference(name);
		} else {
			System.out.println("Erreur : élément non trouvé ou invalide.");
		}

		return null;
	}
}