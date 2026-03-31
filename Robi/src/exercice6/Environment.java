package exercice6;

import java.util.HashMap;

/**
 * La classe Environment représente un environnement contenant des variables
 * nommées, avec la possibilité d'avoir un environnement parent pour la
 * recherche hiérarchique.
 */
public class Environment {
	// Map contenant les variables de l’environnement, associées à leur nom
	public HashMap<String, Reference> variables = new HashMap<>();

	// Environnement parent, utilisé pour les recherches en cascade
	private Environment parent;

	/**
	 * Constructeur sans paramètre, crée un environnement sans parent.
	 */
	public Environment() {
		this.parent = null;
	}

	/**
	 * Constructeur avec parent, permet de créer un environnement lié à un
	 * environnement parent.
	 * 
	 * @param parent l’environnement parent
	 */
	public Environment(Environment parent) {
		this.parent = parent;
	}

	/**
	 * Ajoute une référence dans l’environnement courant.
	 * 
	 * @param name le nom de la variable
	 * @param ref  la référence associée à ce nom
	 */
	public void addReference(String name, Reference ref) {
		variables.put(name, ref);
	}

	/**
	 * Récupère une référence à partir de son nom. Le nom peut contenir des points
	 * (ex: "personne.nom") pour accéder aux références imbriquées. Si la référence
	 * n’est pas trouvée dans l’environnement courant, la recherche se fait dans le
	 * parent.
	 * 
	 * @param name le nom de la référence à rechercher
	 * @return la référence trouvée, ou null si non trouvée
	 */
	public Reference getReferenceByName(String name) {
		if (name == null || name.isEmpty()) {
			return null; // Éviter NullPointerException si le nom est nul ou vide
		}
		// Découpe du nom en parties si notation pointée (ex: "a.b.c")
		String[] parts = name.split("\\.");
		// Recherche la première partie dans les variables locales
		Reference current = variables.get(parts[0]);

		// Si non trouvée localement, recherche dans l’environnement parent
		if (current == null && parent != null) {
			current = parent.getReferenceByName(name);
		}

		// Parcours des sous-éléments s’il y en a (notation pointée)
		if (current != null) {
			for (int i = 1; i < parts.length && current != null; i++) {
				current = current.getChild(parts[i]);
			}
		}
		return current;
	}

	/**
	 * Supprime une référence de l’environnement courant.
	 * 
	 * @param name le nom de la référence à supprimer
	 */
	public void removeReference(String name) {
		variables.remove(name);
	}
}
