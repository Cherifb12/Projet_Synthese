package exercice5;

import java.util.HashMap;
import java.util.Map;

import stree.parser.SNode;

/**
 * Classe qui représente une référence dans l'environnement d'exécution. Elle
 * peut contenir un objet récepteur (receiver), des commandes associées, et des
 * références enfants.
 *
 * @author Cherif Bouberraga
 */
public class Reference {
	private Object receiver;// L'objet récepteur auquel cette référence est associée.
	private Map<String, Command> primitives = new HashMap<>();// Une map associant des noms de commandes à des objets
																// Command.
	Map<String, Reference> children = new HashMap<>();// Une map associant des noms d'enfants à des références
														// d'enfants.

	/**
	 * Constructeur de la classe Reference.
	 *
	 * @param receiver L'objet récepteur auquel cette référence est associée.
	 *
	 */
	public Reference(Object receiver) {
		this.receiver = receiver;
	}

	/**
	 * Récupère l'objet récepteur associé à cette référence.
	 *
	 * @return L'objet récepteur.
	 *
	 */
	public Object getReceiver() {
		return receiver;
	}

	/**
	 * Ajoute une commande (Command) à la référence avec un nom donné.
	 *
	 * @param name Le nom de la commande.
	 * @param cmd  L'objet Command associé au nom.
	 */
	public void addCommand(String name, Command cmd) {
		primitives.put(name, cmd);// Ajoute la commande à la map primitives avec le nom comme clé.
	}

	/**
	 * Ajoute une référence enfant à la référence actuelle avec un nom donné.
	 *
	 * @param name Le nom de l'enfant.
	 * @param ref  La référence enfant à ajouter.
	 */
	public void addchild(String name, Reference ref) {
		children.put(name, ref);// Ajoute l'enfant à la map children avec le nom comme clé.
	}

	/**
	 * Exécute la commande associée au nom de la méthode dans l'expression.
	 *
	 * @param method Le nœud d'expression contenant la méthode à exécuter.
	 * @return Le résultat de l'exécution de la commande.
	 * @throws RuntimeException Si la commande est inconnue.
	 */
	public Reference run(SNode method) {
		String cmdName = method.get(1).contents();// Récupère le nom de la commande à partir de l'expression.
		Command cmd = primitives.get(cmdName);// Recherche la commande dans la map primitives
		if (cmd == null) {
			throw new RuntimeException("Unknown command: " + cmdName);
		}
		return cmd.run(this, method);
	}

	/**
	 * Récupère la référence enfant associée à un nom donné.
	 *
	 * @param name Le nom de l'enfant à récupérer.
	 * @return La référence enfant associée au nom.
	 */
	public Reference getChild(String name) {
		return children.get(name);// Retourne la référence enfant associée au nom.
	}

}
