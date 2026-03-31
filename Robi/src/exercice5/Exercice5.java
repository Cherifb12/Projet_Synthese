package exercice5;

import java.awt.Color;

/*
        (space setColor black)  
        (robi setColor yellow)
        (space sleep 2000)
        (space setColor white)  
        (space sleep 1000)        
        (space add robi (GRect new))
        (robi setColor green)
        (robi translate 100 50)
        (space del robi)
        (robi setColor red)                  
        (space sleep 1000)
        (robi translate 100 0)
        (space sleep 1000)
        (robi translate 0 50)
        (space sleep 1000)
        (robi translate -100 0)
        (space sleep 1000)
        (robi translate 0 -40) )
        
        
(space add robi (rect.class new))
(robi translate 130 50)
(robi setColor yellow)
(space add momo (oval.class new))
(momo setColor red)
(momo translate 80 80)
(space add pif (image.class new alien.gif))
(pif translate 100 0)
(space add hello (label.class new "Hello world"))
(hello translate 10 10)
(hello setColor black)

*/

import java.awt.Dimension;
import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.Iterator;
import java.util.List;
import java.awt.Dimension;
import graphicLayer.GBounded;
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
 * Commande pour changer la couleur d'un élément graphique.
 */
class SetColor implements Command {
	@Override
	public Reference run(Reference receiver, SNode method) {
		try {
			// Récupère la couleur demandée par le nom
			Color couleur = Tools.getColorByName(method.get(2).contents());
			// Vérifie si l'élément à colorier est une instance de GElement
			if (receiver.getReceiver() instanceof GElement) {
				((GElement) receiver.getReceiver()).setColor(couleur);
				if (receiver.getReceiver() instanceof GContainer) { // il rafraîchit le conteneur si l'element est un
																	// container
					((GContainer) receiver.getReceiver()).repaint();
				}
			}
		} catch (Exception e) {
			System.err.println("Erreur dans SetColor : " + e.getMessage()); // erreur si la couleur n'existe pas
		}
		return null;
	}
}

/**
 * Commande pour déplacer un élément graphique.
 */
class Translate implements Command {
	/**
	 * Déplace un élément graphique selon des coordonnées spécifiées.
	 *
	 * @param receiver L'élément sur lequel la commande est exécutée.
	 * @param method   Le nœud du script contenant les paramètres.
	 * @return Référence à l'élément (toujours null ici).
	 */
	@Override
	public Reference run(Reference receiver, SNode method) {
		try {
			// Récupère les coordonnées de déplacement
			int dx = Integer.parseInt(method.get(2).contents());
			int dy = Integer.parseInt(method.get(3).contents());

			if (receiver.getReceiver() instanceof GElement) {
				// Applique la translation sur l'élément
				((GElement) receiver.getReceiver()).translate(new Point(dx, dy));
				if (receiver.getReceiver() instanceof GContainer) {
					((GContainer) receiver.getReceiver()).repaint();
				}
			}
		} catch (NumberFormatException e) {
			System.err.println("Erreur dans Translate : coordonnées invalides.");
		}
		return null;
	}
}

/**
 * Classe représentant la commande NewElement, permettant de créer un nouvel
 * élément graphique.
 */
class NewElement implements Command {
	/**
	 * Crée une nouvelle instance d'un élément graphique.
	 *
	 * @param reference La référence qui appelle cette commande.
	 * @param method    Le nœud du script contenant les paramètres.
	 * @return La référence de l'élément créé.
	 */
	public Reference run(Reference reference, SNode method) {
		try {
			// Crée une instance d'un élément graphique.
			@SuppressWarnings("unchecked")
			GElement e = ((Class<GElement>) reference.getReceiver()).getDeclaredConstructor().newInstance();
			// Crée une nouvelle référence pour l'élément
			Reference ref = new Reference(e);
			// Ajoute des commandes supplémentaires à l'élément créé
			ref.addCommand("setColor", new SetColor());
			ref.addCommand("translate", new Translate());
			ref.addCommand("setDim", new SetDim());
			return ref;
		} catch (Exception e) {// Gère les erreurs lors de la création de l'élément
			e.printStackTrace();
		}
		return null;
	}
}

/**
 * Classe représentant la commande NewString, permettant de créer une nouvelle
 * chaîne de texte (GString).
 */
class NewString implements Command {
	/**
	 * Crée une nouvelle chaîne de texte.
	 *
	 * @param reference La référence qui appelle cette commande.
	 * @param method    Le nœud du script contenant les paramètres.
	 * @return La référence de la chaîne de texte créée.
	 */
	public Reference run(Reference reference, SNode method) {
		GElement e = null;
		try {
			// Création d'un objet GString avec le texte spécifié
			String text = method.get(2).contents();
			e = new GString(text);
		} catch (Exception ex) { // Gère les erreurs lors de la création de la chaîne
			ex.printStackTrace();
		}
		// Crée une nouvelle référence pour l'objet créé
		Reference ref = new Reference(e);
		// Ajoute des commandes supplémentaires à la chaîne
		ref.addCommand("setColor", new SetColor());
		ref.addCommand("translate", new Translate());

		return ref;
	}
}

/**
 * Classe représentant la commande NewImage, permettant de créer une nouvelle
 * image.
 */
class NewImage implements Command {
	/**
	 * Crée une nouvelle image à partir d'un fichier.
	 *
	 * @param reference La référence qui appelle cette commande.
	 * @param method    Le nœud du script contenant les paramètres.
	 * @return La référence de l'image créée.
	 */
	public Reference run(Reference reference, SNode method) {
		try {
			// Récupère le nom du fichier image
			String filename = method.get(2).contents();
			System.out.println("Chargement de l'image depuis : " + filename); // Affichage du chemin de l'image
			// Crée une instance d'image à partir du fichier
			Image imageInstance = Toolkit.getDefaultToolkit().createImage(filename);
			if (imageInstance != null) {
				System.out.println("Image chargée avec succès!"); // Si l'image est correctement chargée
			}
			// Crée un élément graphique de type GImage à partir de l'image
			GImage gImage = new GImage(imageInstance);
			// Crée une référence pour l'image
			Reference ref = new Reference(gImage);
			ref.addCommand("translate", new Translate());
			gImage.repaint();
			return ref;
		} catch (Exception e) {
			// Gère les erreurs si le fichier image est introuvable
			System.err.println("Erreur : Fichier image non trouvé ou problème de chargement !");
			e.printStackTrace();
			return null;
		}
	}
}

/**
 * Classe représentant la commande Sleep, permettant de faire une pause dans
 * l'exécution du script.
 */
class Sleep implements Command {
	/**
	 * Effectue une pause (attente) pendant un certain nombre de millisecondes.
	 *
	 * @param receiver L'élément sur lequel la commande est exécutée.
	 * @param method   Le nœud du script contenant les paramètres.
	 * @return Référence à l'élément (toujours null ici).
	 */
	@Override
	public Reference run(Reference receiver, SNode method) {
		try {
			// Récupère la durée de la pause
			int duration = Integer.parseInt(method.get(2).contents());
			// Effectue une pause pendant la durée spécifiée
			Thread.sleep(duration);
		} catch (InterruptedException | NumberFormatException e) {
			// Gère les erreurs pendant la pause
			System.err.println("Erreur lors du sleep : " + e.getMessage());
		}
		return null;
	}
}

/**
 * Classe représentant la commande AddElement, permettant d'ajouter un élément
 * dans un conteneur.
 */
class AddElement implements Command {
	private Environment env;

	/**
	 * Constructeur qui initialise l'environnement.
	 *
	 * @param env L'environnement d'exécution.
	 */
	public AddElement(Environment env) {
		this.env = env;
	}

	/**
	 * Ajoute un élément dans un conteneur.
	 *
	 * @param receiver L'élément sur lequel la commande est exécutée (le conteneur).
	 * @param method   Le nœud du script contenant les paramètres.
	 * @return La référence de l'élément (le conteneur mis à jour).
	 */
	@Override
	public Reference run(Reference receiver, SNode method) {
		// Vérifie si le récepteur est bien un conteneur (GContainer)
		if (!(receiver.getReceiver() instanceof GContainer)) {
			throw new RuntimeException("Cible non valide : ce n'est pas un conteneur.");
		}

		// Récupère le nom de l'élément et l'expression qui définit cet élément
		String name = method.get(2).contents(); // Nom de l'élément à ajouter
		SNode elementExpr = (SNode) method.get(3); // Expression pour créer l'élément

		// Crée l'élément via l'interpréteur
		Reference childRef = new Interpreter(env).compute(elementExpr);

		// Vérifie si l'élément créé est valide
		if (childRef == null || !(childRef.getReceiver() instanceof GElement)) {

			System.err.println("Erreur : l'élément créé est invalide.");
			return null;
		}
		// Récupère le conteneur cible
		GContainer container = (GContainer) receiver.getReceiver();

		GElement element = (GElement) childRef.getReceiver();

		container.addElement(element);// Ajoute l'élément au conteneur
		env.addReference(name, childRef); // Ajoute la référence dans l'environnement
		receiver.addchild(name, childRef);// Ajoute l'élément au conteneur

		// Ajoute des commandes supplémentaires à l'élément
		childRef.addCommand("add", new AddElement(env));
		childRef.addCommand("setColor", new SetColor());
		childRef.addCommand("translate", new Translate());
		if (element instanceof GContainer) {
			childRef.addCommand("del", new DelElement(env)); // Si c'est un conteneur, permet de le supprimer
		}
		container.repaint();

		return receiver;
	}

}

/**
 * Classe représentant la commande SetDim, permettant de définir la taille
 * (dimensions) d'un élément.
 */
class SetDim implements Command {
	/**
	 * Définit les dimensions (largeur et hauteur) d'un élément graphique.
	 *
	 * @param receiver L'élément sur lequel la commande est exécutée.
	 * @param method   Le nœud du script contenant les paramètres.
	 * @return Référence à l'élément (toujours null ici).
	 */

	@Override
	public Reference run(Reference receiver, SNode method) {
		try {
			// Récupère les dimensions depuis la commande
			int width = Integer.parseInt(method.get(2).contents());
			int height = Integer.parseInt(method.get(3).contents());
			Dimension newSize = new Dimension(width, height);

			// Applique aux éléments GBounded (GRect, GOval, GImage, etc.)
			if (receiver.getReceiver() instanceof GBounded) {
				((GBounded) receiver.getReceiver()).setDimension(newSize);
			}
			// Gère aussi GSpace si nécessaire
			else if (receiver.getReceiver() instanceof GSpace) {
				((GSpace) receiver.getReceiver()).changeWindowSize(newSize);
			}
			if (receiver.getReceiver() instanceof GContainer) {
				((GContainer) receiver.getReceiver()).repaint();
			}
			return receiver;
		} catch (NumberFormatException e) {
			throw new RuntimeException("Dimensions invalides. Utilisez des nombres.", e);
		} catch (Exception e) {
			throw new RuntimeException("Erreur dans SetDim: " + e.getMessage(), e);
		}
	}
}

/**
 * Classe représentant la commande DelElement, permettant de supprimer un
 * élément d'un conteneur.
 */
class DelElement implements Command {
	private Environment environment;

	/**
	 * Constructeur qui initialise l'environnement.
	 *
	 * @param env L'environnement d'exécution.
	 */

	public DelElement(Environment env) {
		this.environment = env;
	}

	/**
	 * Supprime un élément d'un conteneur.
	 *
	 * @param reference L'élément sur lequel la commande est exécutée (le
	 *                  conteneur).
	 * @param method    Le nœud du script contenant les paramètres.
	 * @return La référence du conteneur après suppression de l'élément.
	 */
	@Override
	public Reference run(Reference reference, SNode method) {
		try {
			// Vérifie que le récepteur est un conteneur
			if (!(reference.getReceiver() instanceof GContainer)) {
				System.err.println("Erreur : la cible n'est pas un conteneur.");
				return null;
			}

			GContainer container = (GContainer) reference.getReceiver();
			String name = method.get(2).contents(); // Nom de l'élément à supprimer (ex. "robi")

			// Recherche parmi les enfants du conteneur
			Reference elementRef = reference.getChild(name);

			if (elementRef != null && elementRef.getReceiver() instanceof GElement) {
				GElement element = (GElement) elementRef.getReceiver();

				// Supprime l'élément du conteneur
				container.removeElement(element);
				container.repaint(); // Redessine le conteneur

				// Supprime la référence parmi les enfants du conteneur
				reference.children.remove(name);

				System.out.println("Élément supprimé : " + name);
			} else {
				System.out.println("Erreur : élément '" + name + "' non trouvé dans ce conteneur.");
			}
		} catch (Exception e) {
			System.err.println("Erreur dans DelElement : " + e.getMessage());
		}
		return null;
	}
}

/**
 * Classe principale qui gère l'exécution des commandes graphiques et
 * l'interpréteur.
 */
public class Exercice5 {
	// Une seule variable d'instance

	public Iterator<SNode> itor; // Déjà public dans votre version
	public Environment environment = new Environment();

	/**
	 * Exécute un script d'instructions.
	 *
	 * @param script Le script à exécuter.
	 */
	private void runScript(String script) {
		System.out.println("[DEBUG] Début d'exécution du script");
		System.out.println("[DEBUG] Script à exécuter: " + script);

		try {
			SParser<SNode> parser = new SParser<>();
			List<SNode> rootNodes = parser.parse(script);
			System.out.println("[DEBUG] Nombre de commandes à exécuter: " + rootNodes.size());

			Interpreter interpreter = new Interpreter(environment);

			for (SNode node : rootNodes) {
				System.out.println("[DEBUG] Exécution de la commande: " + node);
				Reference result = interpreter.compute(node);
				if (result != null) {
					System.out.println("[DEBUG] Résultat de la commande: " + result.getReceiver());
				}
				Thread.sleep(100); // Petite pause pour voir les messages
			}
		} catch (IOException e) {
			System.err.println("[ERROR] Erreur de parsing: " + e.getMessage());
		} catch (InterruptedException e) {
			System.err.println("[ERROR] Interruption pendant l'exécution");
		}

		System.out.println("[DEBUG] Fin d'exécution du script");
	}

	// Cette méthode est appelée par le main pour exécuter un script en une seule
	// fois.
	public void oneShot(String script) {

	}

	public Exercice5() {
		GSpace space = new GSpace("Exercice 5", new Dimension(200, 100));
		space.open();
		environment = new Environment();
		System.out.println("je suis dans exo5 ");

		Reference spaceRef = new Reference(space);
		Reference rectClassRef = new Reference(GRect.class);
		Reference ovalClassRef = new Reference(GOval.class);
		Reference imageClassRef = new Reference(GImage.class);
		Reference stringClassRef = new Reference(GString.class);

		spaceRef.addCommand("setColor", new SetColor());
		spaceRef.addCommand("sleep", new Sleep());
		spaceRef.addCommand("translate", new Translate());

		spaceRef.addCommand("setDim", new SetDim());

		spaceRef.addCommand("add", new AddElement(environment));
		spaceRef.addCommand("del", new DelElement(environment));

		rectClassRef.addCommand("new", new NewElement());
		ovalClassRef.addCommand("new", new NewElement());
		imageClassRef.addCommand("new", new NewImage());
		stringClassRef.addCommand("new", new NewString());

		environment.addReference("space", spaceRef);
		environment.addReference("Rect", rectClassRef);
		environment.addReference("Oval", ovalClassRef);
		environment.addReference("Image", imageClassRef);
		environment.addReference("Label", stringClassRef);

	}

	private void mainLoop() {
		while (true) {
			// Affiche le prompt pour que l'utilisateur entre une commande
			System.out.print("> ");
			// Lecture de la saisie de l'utilisateur (fin de la série de S-expressions)
			String input = Tools.readKeyboard();
			// Appel de parseScript pour analyser l'entrée
			parseScript(input);
			// Appel de exec pour exécuter les S-expressions analysées
			exec();
		}
	}

	public void parseScript(String script) {
		SParser<SNode> parser = new SParser<>();
		try {
			List<SNode> nodes = parser.parse(script);
			itor = nodes.iterator();
		} catch (Exception e) {
			System.err.println("Erreur parsing : " + e.getMessage());
		}
	}

	public void exec() {
		while (itor != null && itor.hasNext()) {
			new Interpreter(environment).compute(itor.next());
		}
		// Forcer le rafraîchissement graphique après exécution
		GSpace space = getSpace();
		if (space != null) {
			space.repaint(); // Demande un redessin complet
			try {
				Thread.sleep(100); // Attend 100ms pour que le rendu soit terminé
			} catch (InterruptedException e) {
				System.err.println("Erreur dans exec : " + e.getMessage());
			}
		}
	}

	public GSpace getSpace() {
		return (GSpace) environment.getReferenceByName("space").getReceiver();
	}

//    public void parseScript(String s) {
//            
//            SParser<SNode> parser = new SParser<>();
//        // compilation
//        List<SNode> compiled = null;
//        try {
//                compiled = parser.parse(s);
//                itor = compiled.iterator();
//
//        } catch (IOException e) {
//                // TODO Auto-generated catch block
//                e.printStackTrace();
//        }
//        
//    }

//    // creation du parser
//    SParser<SNode> parser = new SParser<>();
//    // compilation
//    List<SNode> compiled = null;
//    try {
//            compiled = parser.parse(input);
//    } catch (IOException e) {
//            // TODO Auto-generated catch block
//            e.printStackTrace();
//    }
//    // execution des s-expressions compilees
//    Iterator<SNode> itor = compiled.iterator();
//    while (itor.hasNext()) {
//            new Interpreter(environment).compute(itor.next());
//    }
//    public void exec() {
//        
//    }

	public static void main(String[] args) {
		Exercice5 ex = new Exercice5();
		ex.mainLoop();
	}

}