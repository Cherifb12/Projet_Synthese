package exercice4;

import java.util.HashMap;
import java.util.Map;
import stree.parser.SNode;

/**
 * Représente une référence vers un objet avec ses commandes disponibles. Fait
 * le lien entre un objet graphique et ses primitives d'exécution.
 */
public class Reference {
	// L'objet graphique référencé (GSpace, GRect, etc.)
	Object receiver;

	// Commandes disponibles pour ce receiver (primitives)
	Map<String, Command> primitives;

	// Environnement parent (pour résolution des références)
	Environment environment;

	public Reference(Object receiver) {
		this.receiver = receiver;
		primitives = new HashMap<String, Command>();
	}

	// Accesseurs standards
	public Object getReceiver() {
		return receiver;
	}

	public void setReceiver(Object receiver) {
		this.receiver = receiver;
	}

	public Map<String, Command> getPrimitives() {
		return primitives;
	}

	public void setPrimitives(Map<String, Command> primitives) {
		this.primitives = primitives;
	}

	public Environment getEnvironment() {
		return environment;
	}

	public void setEnvironment(Environment environment) {
		this.environment = environment;
	}

	/**
	 * Récupère une commande par son nom
	 * 
	 * @param selector Le nom de la commande
	 * @return La commande ou null si non trouvée
	 */
	public Command getCommandByName(String selector) {
		return primitives.get(selector);
	}

	/**
	 * Exécute une S-expression sur cette référence
	 * 
	 * @param e La S-expression à exécuter
	 * @return Le résultat de l'exécution
	 */
	public Reference run(SNode e) {
		// 1. Extraction du nom de la commande
		String selector = e.get(1).contents();

		// 2. Récupération de l'implémentation
		Command c = this.getCommandByName(selector);

		// 3. Exécution
		return c.run(this, e);
	}

	/**
	 * Ajoute une nouvelle commande à cette référence
	 * 
	 * @param selector Le nom de la commande
	 * @param p        L'implémentation de la commande
	 */
	public void addCommand(String selector, Command p) {
		primitives.put(selector, p);
	}
}